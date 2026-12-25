# Follow-up probes on integrated fixture candidate

Source pin 70f457dfbb1cc978999d9de729fb655cb5c1bfde, previous four probes retained from initial candidate and two additional integration negative probes. QA-MIC-PROBE-05 checks invalid urgency admission cannot consume all 256 agent slots (P-01/P-12). QA-MIC-PROBE-06 checks a future receipt cannot advance FSM clock past actual scheduler tick (P-01/P-13). The probe runner is intentionally not MIC acceptance; exact observed outputs will determine status. Do not infer gameplay-level impact from direct fixture APIs.
