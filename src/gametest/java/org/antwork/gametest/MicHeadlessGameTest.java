package org.antwork.gametest;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import org.antwork.core.biology.*;
import org.antwork.core.identity.*;
import org.antwork.core.mic.*;
import org.antwork.core.pheromone.PheromoneChannel;
import org.antwork.core.simulation.FidelityTier;
import org.antwork.core.species.*;
import org.antwork.fabric.AntworkMod;
import static org.antwork.core.mic.BrainContracts.*;

public final class MicHeadlessGameTest {
    @GameTest
    public void headlessBrainUsesServerRegistry(GameTestHelper helper){
        var registry=AntworkMod.runtimeFor(helper.getLevel().getServer()).speciesRegistry();
        var colony=new ColonyId(1);var ant=new AntId(1,1);
        var runtime=new HeadlessMicRuntime(registry,123);
        Scope scope=new Scope("fixture","overworld",colony);
        Target food=new Target("food",Kind.FOOD,scope,new Position(1,0,0),Origin.LOCAL,ant,0,100,1,true);
        Target home=new Target("home",Kind.HOME,scope,new Position(0,0,0),Origin.LOCAL,ant,0,100,1,true);
        int reports=0;
        for(long t=0;t<20;t++){
            var bio=new AntBiologicalState(ant,colony,LasiusNigerProfile.ID,Caste.WORKER,LifeStage.ADULT,0,false,1000,t,ColonyMaturityStage.FOUNDING_EARLY,null);
            var s=new Snapshot(t,1,scope,new Position(0,0,0),bio,FidelityTier.INDIVIDUAL,"fixture-1",Traits.neutral(),Traits.neutral(),false,List.of(food,home));
            var outcome=runtime.tick(s,Map.of(Goal.FORAGE,10000));
            if(outcome.receipt().filter(x->x.intent().action()==BehaviorMachine.Action.REPORT_DISCOVERY&&x.result()==BehaviorMachine.Result.SUCCESS).isPresent())reports++;
        }
        if(reports==0||runtime.sample(new ScopedSignals.Cell(scope,PheromoneChannel.FORAGING_TRAIL,food.pos()),19)<=0)
            throw new AssertionError("headless report/trail integration did not progress");
        System.out.println("[ANTWORK_MIC_HEADLESS_GAMETEST_OK]");
        helper.succeed();
    }
}
