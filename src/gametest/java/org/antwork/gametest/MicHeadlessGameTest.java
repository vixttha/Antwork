package org.antwork.gametest;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import org.antwork.core.biology.*;
import org.antwork.core.identity.*;
import org.antwork.core.mic.*;
import org.antwork.core.simulation.FidelityTier;
import org.antwork.core.species.*;
import org.antwork.fabric.AntworkMod;
import static org.antwork.core.mic.BrainContracts.*;

public final class MicHeadlessGameTest {
    @GameTest
    public void headlessBrainUsesServerRegistry(GameTestHelper helper){
        var registry=AntworkMod.runtimeFor(helper.getLevel().getServer()).speciesRegistry();
        var colony=new ColonyId(1);var ant=new AntId(1,1);
        var brain=new MechanicalBrain(ant,registry,123,false);
        int accepted=0;
        for(long t=0;t<20;t++){
            var bio=new AntBiologicalState(ant,colony,LasiusNigerProfile.ID,Caste.WORKER,LifeStage.ADULT,0,false,1000,t,ColonyMaturityStage.FOUNDING_EARLY,null);
            var s=new Snapshot(t,1,new Scope("fixture","overworld",colony),new Position(0,0,0),bio,FidelityTier.INDIVIDUAL,"fixture-1",Traits.neutral(),Traits.neutral(),false,List.of());
            var c=new Candidate(new Choice(Goal.MAINTAIN,null),new Factors(5000,0,0,0,5000));
            var i=brain.tick(s,List.of(c));
            if(i.isPresent()){
                if(brain.accept(s,i.get(),BehaviorMachine.Result.SUCCESS).isEmpty()||brain.accept(s,i.get(),BehaviorMachine.Result.SUCCESS).isPresent())throw new AssertionError("fixture receipt");
                accepted++;
            }
        }
        if(accepted==0)throw new AssertionError("headless fixture did not progress");
        System.out.println("[ANTWORK_MIC_HEADLESS_GAMETEST_OK]");
        helper.succeed();
    }
}
