module debris {
    requires java.desktop;
    requires com.googlecode.lanterna;
    requires org.apache.logging.log4j.core;
    requires it.unimi.dsi.fastutil;
    requires org.checkerframework.checker.qual;
    requires com.google.gson;
    requires ini4j;
    requires jorbis;
    requires org.apache.logging.log4j;
    requires org.apache.commons.rng.simple;
    requires org.apache.commons.rng.core;
    requires org.apache.commons.rng.api;
    requires jdk.unsupported;

    opens debris to com.google.gson;
    opens debris.world to com.google.gson;
    opens debris.cube to com.google.gson;
    opens debris.cube.content to com.google.gson;
    opens debris.cube.ability to com.google.gson;
    opens debris.cube.map to com.google.gson;

    exports debris;
    exports debris.option;
    exports debris.assets;
    exports debris.cube;
    exports debris.cube.ability;
    exports debris.cube.content;
    exports debris.cube.map;
    exports debris.render.screen;
    exports debris.world;
    exports debris.world.event;

    opens debris.assets to com.google.gson;
    exports debris.data;
    opens debris.data to com.google.gson;
}