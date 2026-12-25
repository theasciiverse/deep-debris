import debris.cube.CubeRegistry;
import debris.world.GameMode;
import debris.world.World;

import static debris.Game.tickTime;

public abstract class WorldTester extends GameTester{
    protected final World world;

    private long lastUpdateTime;

    protected int updateCount = 0;
    protected int lastSecond = 0;
    protected int tps;

    /**
     * The total quantity of ticks elapsed in the simulation.
     */
    protected long totalTicks = 0;

    protected WorldTester() {
        this.world = new World("TEST",0L, GameMode.SURVIVAL, (byte) 8, 0, CubeRegistry.getRegistry().getSize(), null);
    }

    protected void doRunLoop() {
        nextGameLoop();

        //Update FPS/TPS
        int thisSecond = (int) (lastUpdateTime / 1000000000);
        if (thisSecond > lastSecond)
        {
            tps = updateCount;
            updateCount = 0;
            lastSecond = thisSecond;
        }
    }

    private void nextGameLoop() {
        long now = System.nanoTime();
        if(now-lastUpdateTime>=tickTime) { //Attempt to tick game.
            lastUpdateTime=now;
            updateCount++;

            //Tick when the game is unpaused.
            if(!world.isLookMode() && !world.paused) {
                //Tick world.
                world.tick();
                totalTicks++;
            }

        }
    }

}
