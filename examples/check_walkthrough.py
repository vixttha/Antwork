"""Ordinary README example replay in disposable directories; no product or host writes."""
import argparse
import hashlib
import json
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
PACKAGE = None
def invoke(root, *args, report=False):
    p = subprocess.run([sys.executable, "-X", "utf8", "-B", str(PACKAGE / "tools/library.py"), *args],
                       cwd=root, capture_output=True, text=True, encoding="utf-8")
    if p.returncode:
        raise RuntimeError(f"{args}: {p.returncode}: {p.stderr[:1000]}")
    return json.loads(p.stdout) if report else p.stdout
def write(root, path, obj):
    dest = root / path
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")
def digest_tree(root):
    return {str(p.relative_to(root)): hashlib.sha256(p.read_bytes()).hexdigest()
            for p in root.rglob("*") if p.is_file() and "__pycache__" not in p.parts}
def fixture(name):
    return json.loads((HERE / "fixtures" / name).read_text(encoding="utf-8"))

def main(argv=None):
    global PACKAGE
    parser = argparse.ArgumentParser(description=__doc__, allow_abbrev=False)
    parser.add_argument("source", type=Path)
    PACKAGE = parser.parse_args(argv).source.absolute()
    invoke(PACKAGE, "check", "--expect-empty")
    with tempfile.TemporaryDirectory(prefix="provenistem-readme-") as temp:
        before, after = Path(temp) / "before", Path(temp) / "after"
        for root in (before, after):
            shutil.copytree(PACKAGE, root, ignore=shutil.ignore_patterns("__pycache__"))
            write(root, "ideas/records/IDEA-000001.json", fixture("idea.json"))
        write(after, "features/records/FEAT-000001.json", fixture("feature.json"))
        dossier = after / "context/ideas/IDEA-000001.md"
        dossier.parent.mkdir(parents=True)
        dossier.write_text("# IDEA-000001 — Context\n\n[Canonical record](../../ideas/records/IDEA-000001.json)\n\nSynthetic rationale: offline review avoids requiring a hosted service.\n", encoding="utf-8")
        for root in (before, after):
            invoke(root, "build", "--root", str(root))
            invoke(root, "check", "--root", str(root), "--context")
        basis_report = invoke(after, "prioritize", "--root", str(after), "--basis", report=True)
        # The documented basis is the algorithm/digest object; allow the report's basis wrapper.
        basis = basis_report.get("basis", basis_report)
        basis = {k: basis[k] for k in ("algorithm", "digest")}
        assert basis["algorithm"] == "provenistem-catalog-sha256-v1" and len(basis["digest"]) == 64
        write(after, "prioritization/assessments.json", {
            "schema_version":1, "basis":basis,
            "weights":{"importance":48,"urgency":20,"foundational_value":20,"relative_ease":12},
            "assessments":[{"idea_id":"IDEA-000001","assessment_status":"draft",
              "importance":"unknown","urgency":"unknown","foundational_value":"unknown","complexity":"unknown",
              "risk":"unknown","readiness":"unknown","confidence":"unknown","disposition":"unresolved",
              "prerequisites":[],"external_blockers":[],"unresolved_material_risk":True,
              "reasoning":{k:"Not assessed." for k in ("importance","urgency","foundational_value","complexity","risk","readiness","confidence","disposition","dependencies")},
              "source_references":["ideas/records/IDEA-000001.json"]}]})
        write(after, "capture/proposal.json", {"schema_version":1,
          "basis":dict(basis,target_kind="local"),
          "sources":[{"id":"S000001","kind":"conversation","description":"Fictional offline review discussion","locator":None,"attribution":"joint"}],
          "items":[{"id":"C000001","classification":"requirement","source_ids":["S000001"],
            "match_disposition":"refinement","candidate_ids":["IDEA-000001"],"target_id":"IDEA-000001",
            "summary":"Propose offline review guidance","rationale":"Fictional discussion raised offline use.",
            "uncertainties":["No real owner decision"],"review_state":"pending","operation":"append_context",
            "payload":{"body":"Proposed: explain offline review prerequisites."}}]})
        prior = (digest_tree(before), digest_tree(after))
        rel = invoke(after,"relationships","--root",str(after),"--id","IDEA-000001","--format","json",report=True)
        assert "FEAT-000001" in json.dumps(rel)
        pri = invoke(after,"prioritize","--root",str(after),"--format","json",report=True)
        assert "IDEA-000001" in json.dumps(pri)
        cap = invoke(after,"capture","--root",str(after),"--format","json",report=True)
        assert cap["freshness"] == "current" and cap["summary"]["review_state"] == {"pending":1}
        assert cap["items"][0]["item"]["id"] == "C000001"
        req = ["search","--root",str(after),"--term","offline","--limit","1","--format","json"]
        page = invoke(after,*req,report=True)
        assert page["pagination"]["total_matches"] == 2 and page["pagination"]["next_offset"] == 1
        search_basis = page["basis"]
        if isinstance(search_basis,dict): search_basis = search_basis["digest"]
        second = invoke(after,*req,"--offset","1","--expect-basis",search_basis,"--expect-query",page["query_digest"]["digest"],report=True)
        assert len(page["results"]) == len(second["results"]) == 1
        assert {page["results"][0]["id"], second["results"][0]["id"]} == {"IDEA-000001", "FEAT-000001"}
        assert not second["pagination"]["has_more"]
        assert all(x in json.dumps([page,second]) for x in ("IDEA-000001","FEAT-000001"))
        comparison = invoke(after,"compare","--before-root",str(before),"--after-root",str(after),"--format","json",report=True)
        assert any(row["id"] == "FEAT-000001" and row["classification"] == "added" for row in comparison["results"])
        assert comparison["summary"]["combined"]["canonical_edges"]["added"] == 1
        assert prior == (digest_tree(before),digest_tree(after)), "read-only commands changed input bytes"
        # Three independently prepared observations of the same fictional idea.
        roots = [Path(temp) / f"history-{n}" for n in (1, 2, 3)]
        for root, reason in zip(roots, ("A", "B", "A")):
            shutil.copytree(before, root, ignore=shutil.ignore_patterns("__pycache__"))
            row = fixture("idea.json")
            row["lifecycle_status"] = "adopted"
            row["decision"] = {"decided_by":"owner","decided_at":"2026-11-29T12:00:00Z","reason":f"Synthetic decision {reason}."}
            write(root,"ideas/records/IDEA-000001.json",row)
            invoke(root,"build","--root",str(root))
            invoke(root,"check","--root",str(root),"--context")
        history_before = [digest_tree(root) for root in roots]
        hreq = ["history"]
        for ordinal, root in enumerate(roots,1):
            hreq += ["--snapshot",json.dumps({"root":str(root),"label":f"Observation {ordinal}"})]
        hreq += ["--id","IDEA-000001","--include-initial","--details","--limit","2","--format","json"]
        hp = invoke(before,*hreq,report=True)
        assert hp["summary"]["observations"] == 3 and hp["summary"]["pairs"] == 2
        assert hp["pagination"]["total"] == 3 and hp["pagination"]["next_offset"] == 2
        assert hp["results"][0]["row_type"] == "initial"
        assert "decision" in hp["results"][1]["dimensions"]
        hn = invoke(before,*hreq,"--offset","2","--expect-sequence",hp["sequence_digest"]["digest"],"--expect-history",hp["request_digest"]["digest"],report=True)
        assert len(hn["results"]) == 1 and not hn["pagination"]["has_more"]
        assert hn["results"][0]["observation"] == 3
        assert "decision" in {v["projection"] for v in hn["results"][0]["recurrence"]}
        assert [v["present"] for v in hn["selection"]["presence"]] == [True, True, True]
        assert "no independent" in hn["authority"]
        assert history_before == [digest_tree(root) for root in roots]
        print("History walkthrough passed: three ordered observations, decision change and recurrence, bound continuation and input bytes preserved")
    print("README walkthrough passed: blank check, synthetic validation, relationships, draft priority, pending capture, bound search pages, comparison and byte preservation")

if __name__ == "__main__":
    main()
