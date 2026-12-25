package debris.cube.ability;

import debris.Game;
import debris.option.KeyList;
import debris.render.screen.WorldScreen;
import debris.world.event.WorldEvent;

public class ShadowTransmission extends Ability {
    public ShadowTransmission() {
        super("transmission_(shadow)", WorldEvent.AfterKeyPress,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int pos = world.toMap(caster.x, caster.y, caster.z);
                    int newPos;

                    KeyList keys = Game.getInstance().getSettings().keys;

                    if(input == keys.northKey) {
                        newPos = pos+world.size;
                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, caster.x, (short)(caster.y+1), caster.z, false, caster);
                        }
                    } else if(input == keys.eastKey) {
                        newPos = pos+1;
                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, (short)(caster.x+1), caster.y, caster.z, false, caster);
                        }
                    } else if(input == keys.southKey) {
                        newPos = pos-world.size;
                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, caster.x, (short)(caster.y-1), caster.z, false, caster);
                        }
                    } else if(input == keys.westKey) {
                        newPos = pos-1;
                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, (short)(caster.x-1), caster.y, caster.z, false, caster);
                        }
                    } else if(input == keys.northwestKey) {
                        newPos = pos+world.size-1;
                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, (short)(caster.x-1), (short)(caster.y+1), caster.z, false,
                                    caster);
                        }
                    } else if(input == keys.northeastKey) {
                        newPos = pos+world.size+1;
                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, (short)(caster.x+1), (short)(caster.y+1), caster.z, false,
                                    caster);
                        }
                    } else if(input == keys.southwestKey) {
                        newPos = pos-world.size-1;
                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, (short)(caster.x-1), (short)(caster.y-1), caster.z, false,
                                    caster);
                        }
                    } else if(input == keys.southeastKey) {
                        newPos = pos-world.size+1;
                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, (short)(caster.x+1), (short)(caster.y-1), caster.z, false,
                                    caster);
                        }
                    } else if(input == keys.moveUpKey) {
                        newPos = pos+world.area;
                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, caster.x, caster.y, (short)(caster.z+1), false, caster);
                        }
                    } else if(input == keys.moveDownKey) {
                        newPos = pos-world.area;
                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, caster.x, caster.y, (short)(caster.z-1), false, caster);
                        }
                    }
                    return input;
                });
    }
}
