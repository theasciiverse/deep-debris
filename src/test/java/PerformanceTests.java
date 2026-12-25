import debris.Game;
import debris.cube.CubeRegistry;
import debris.world.CreationType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class PerformanceTests extends WorldTester{
    @Test public void hundredThousandCubes() {
        for(int i = 0; i < 100000; i++) {
            world.createCube(CubeRegistry.getRegistry().fromId("rock"),0,true,world.worldCube, CreationType.WORLD);
        }
        while(totalTicks<Game.second*2) { //Ensure the tps has elapsed the time necessary to be determined.
            doRunLoop();
        }
        while(totalTicks<Game.second*8) {
            doRunLoop();
            Assertions.assertTrue(tps > 10);
        }
    }
}
