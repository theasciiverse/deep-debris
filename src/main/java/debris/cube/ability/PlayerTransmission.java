package debris.cube.ability;

import debris.Game;
import debris.assets.AudioType;
import debris.cube.Cube;
import debris.option.KeyList;
import debris.render.screen.WorldScreen;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;

import java.util.ArrayList;
import java.util.List;

public class PlayerTransmission extends Ability {
    public PlayerTransmission() {
        super("transmission_(player)", WorldEvent.AfterKeyPress,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(world.isOfficialPlayer(caster) && caster != culprit) {
                        //This prevents players from controlling the actions of other players.
                        return input;
                    }
                    PlayerTransmission playerAbility = ((PlayerTransmission)ability);

                    int pos = world.toMap(caster.x, caster.y, caster.z);
                    int newPos;
                    List<Cube> newPosList;
                    Cube posCube;

                    int playerMeleeDamage = 1;
                    long currentTick = world.getTicksElapsed();
                    int playerMeleeRate = (int)(Game.second*0.8);
                    Object2DoubleMap<String> casterData = caster.customData;

                    KeyList keys = Game.getInstance().getSettings().keys;

                    if(input == keys.currentTileKey && WorldScreen.atkHeld) {
                        ability.hiddenData[0] = 1;
                        newPosList = world.cubes.get(pos);

                        if(world.cubes.get(pos).size() > 1) {
                            for(Cube cubeInPos : newPosList) {
                                if(!(cubeInPos.equals(caster))) {
                                    casterData.put("LastHitPos", pos);
                                    if(!casterData.containsKey("FirstHitTime")) {
                                        casterData.put("FirstHitTime", currentTick);
                                    }

                                    if(currentTick-casterData.getDouble("FirstHitTime") > playerMeleeRate) {
                                        playerAbility.performCubeDamageEvents(cubeInPos, playerMeleeDamage);

                                        if(cubeInPos.getHealth() <= 0) {
                                            playerAbility.performCubeKillEvents();
                                        }
                                    }
                                    break;
                                }
                            }
                        }
                    } else if(input == keys.northKey) {
                        newPos = pos+world.size;
                        newPosList = world.cubes.get(newPos);

                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, caster.x, (short)(caster.y+1), caster.z, false, caster);
                        } else if(WorldScreen.atkHeld && !world.isPositionEmpty(newPos) && AbilityMethods.isPosSpillSafe(world, pos, newPos)) {
                            casterData.put("LastHitPos", newPos);
                            if(!casterData.containsKey("FirstHitTime")) {
                                casterData.put("FirstHitTime", currentTick);
                            }

                            if(currentTick-casterData.getDouble("FirstHitTime") > playerMeleeRate) {
                                posCube = newPosList.get(newPosList.size()-1);
                                playerAbility.performCubeDamageEvents(posCube, playerMeleeDamage);

                                if(posCube.getHealth() <= 0) {
                                    playerAbility.performCubeKillEvents();
                                }
                            }
                        }
                    } else if(input == keys.eastKey) {
                        newPos = pos+1;
                        newPosList = world.cubes.get(newPos);

                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, (short)(caster.x+1), caster.y, caster.z, false, caster);
                        } else if(WorldScreen.atkHeld && !world.isPositionEmpty(newPos) && AbilityMethods.isPosSpillSafe(world, pos, newPos)) {
                            casterData.put("LastHitPos", newPos);
                            if(!casterData.containsKey("FirstHitTime")) {
                                casterData.put("FirstHitTime", currentTick);
                            }

                            if(currentTick-casterData.getDouble("FirstHitTime") > playerMeleeRate) {
                                posCube = newPosList.get(newPosList.size()-1);
                                playerAbility.performCubeDamageEvents(posCube, playerMeleeDamage);

                                if(posCube.getHealth() <= 0) {
                                    playerAbility.performCubeKillEvents();
                                }
                            }
                        }
                    } else if(input == keys.southKey) {
                        newPos = pos-world.size;
                        newPosList = world.cubes.get(newPos);

                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, caster.x, (short)(caster.y-1), caster.z, false, caster);
                        } else if(WorldScreen.atkHeld && !world.isPositionEmpty(newPos) && AbilityMethods.isPosSpillSafe(world, pos, newPos)) {
                            casterData.put("LastHitPos", newPos);
                            if(!casterData.containsKey("FirstHitTime")) {
                                casterData.put("FirstHitTime", currentTick);
                            }

                            if(currentTick-casterData.getDouble("FirstHitTime") > playerMeleeRate) {
                                posCube = newPosList.get(newPosList.size()-1);
                                playerAbility.performCubeDamageEvents(posCube, playerMeleeDamage);

                                if(posCube.getHealth() <= 0) {
                                    playerAbility.performCubeKillEvents();
                                }
                            }
                        }
                    } else if(input == keys.westKey) {
                        newPos = pos-1;
                        newPosList = world.cubes.get(newPos);

                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, (short)(caster.x-1), caster.y, caster.z, false, caster);
                        } else if(WorldScreen.atkHeld && !world.isPositionEmpty(newPos) && AbilityMethods.isPosSpillSafe(world, pos, newPos)) {
                            casterData.put("LastHitPos", newPos);
                            if(!casterData.containsKey("FirstHitTime")) {
                                casterData.put("FirstHitTime", currentTick);
                            }

                            if(currentTick-casterData.getDouble("FirstHitTime") > playerMeleeRate) {
                                posCube = newPosList.get(newPosList.size()-1);
                                playerAbility.performCubeDamageEvents(posCube, playerMeleeDamage);

                                if(posCube.getHealth() <= 0) {
                                    playerAbility.performCubeKillEvents();
                                }
                            }
                        }
                    } else if(input == keys.northwestKey) {
                        newPos = pos+world.size-1;
                        newPosList = world.cubes.get(newPos);

                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, (short)(caster.x-1), (short)(caster.y+1), caster.z, false,
                                    caster);
                        } else if(WorldScreen.atkHeld && !world.isPositionEmpty(newPos) && AbilityMethods.isPosSpillSafe(world, pos, newPos)) {
                            casterData.put("LastHitPos", newPos);
                            if(!casterData.containsKey("FirstHitTime")) {
                                casterData.put("FirstHitTime", currentTick);
                            }

                            if(currentTick-casterData.getDouble("FirstHitTime") > playerMeleeRate) {
                                posCube = newPosList.get(newPosList.size()-1);
                                playerAbility.performCubeDamageEvents(posCube, playerMeleeDamage);

                                if(posCube.getHealth() <= 0) {
                                    playerAbility.performCubeKillEvents();
                                }
                            }
                        }
                    } else if(input == keys.northeastKey) {
                        newPos = pos+world.size+1;
                        newPosList = world.cubes.get(newPos);

                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, (short)(caster.x+1), (short)(caster.y+1), caster.z, false,
                                    caster);
                        } else if(WorldScreen.atkHeld && !world.isPositionEmpty(newPos) && AbilityMethods.isPosSpillSafe(world, pos, newPos)) {
                            casterData.put("LastHitPos", newPos);
                            if(!casterData.containsKey("FirstHitTime")) {
                                casterData.put("FirstHitTime", currentTick);
                            }

                            if(currentTick-casterData.getDouble("FirstHitTime") > playerMeleeRate) {
                                posCube = newPosList.get(newPosList.size()-1);
                                playerAbility.performCubeDamageEvents(posCube, playerMeleeDamage);

                                if(posCube.getHealth() <= 0) {
                                    playerAbility.performCubeKillEvents();
                                }
                            }
                        }
                    } else if(input == keys.southwestKey) {
                        newPos = pos-world.size-1;
                        newPosList = world.cubes.get(newPos);

                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, (short)(caster.x-1), (short)(caster.y-1), caster.z, false,
                                    caster);
                        } else if(WorldScreen.atkHeld && !world.isPositionEmpty(newPos) && AbilityMethods.isPosSpillSafe(world, pos, newPos)) {
                            casterData.put("LastHitPos", newPos);
                            if(!casterData.containsKey("FirstHitTime")) {
                                casterData.put("FirstHitTime", currentTick);
                            }

                            if(currentTick-casterData.getDouble("FirstHitTime") > playerMeleeRate) {
                                posCube = newPosList.get(newPosList.size()-1);
                                playerAbility.performCubeDamageEvents(posCube, playerMeleeDamage);

                                if(posCube.getHealth() <= 0) {
                                    playerAbility.performCubeKillEvents();
                                }
                            }
                        }
                    } else if(input == keys.southeastKey) {
                        newPos = pos-world.size+1;
                        newPosList = world.cubes.get(newPos);

                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, (short)(caster.x+1), (short)(caster.y-1), caster.z, false,
                                    caster);
                        } else if(WorldScreen.atkHeld && !world.isPositionEmpty(newPos) && AbilityMethods.isPosSpillSafe(world, pos, newPos)) {
                            casterData.put("LastHitPos", newPos);
                            if(!casterData.containsKey("FirstHitTime")) {
                                casterData.put("FirstHitTime", currentTick);
                            }

                            if(currentTick-casterData.getDouble("FirstHitTime") > playerMeleeRate) {
                                posCube = newPosList.get(newPosList.size()-1);
                                playerAbility.performCubeDamageEvents(posCube, playerMeleeDamage);

                                if(posCube.getHealth() <= 0) {
                                    playerAbility.performCubeKillEvents();
                                }
                            }
                        }
                    } else if(input == keys.moveUpKey) {
                        newPos = pos+world.area;
                        newPosList = world.cubes.get(newPos);

                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, caster.x, caster.y, (short)(caster.z+1), false, caster);
                        } else if(WorldScreen.atkHeld && !world.isPositionEmpty(newPos)) {
                            casterData.put("LastHitPos", newPos);
                            if(!casterData.containsKey("FirstHitTime")) {
                                casterData.put("FirstHitTime", currentTick);
                            }

                            if(currentTick-casterData.getDouble("FirstHitTime") > playerMeleeRate) {
                                posCube = newPosList.get(newPosList.size()-1);
                                playerAbility.performCubeDamageEvents(posCube, playerMeleeDamage);

                                if(posCube.getHealth() <= 0) {
                                    playerAbility.performCubeKillEvents();
                                }
                            }
                        }
                    } else if(input == keys.moveDownKey) {
                        newPos = pos-world.area;
                        newPosList = world.cubes.get(newPos);

                        if(world.canMoveInto(newPos) && !WorldScreen.atkHeld) {
                            world.setCubePosition(caster, caster.x, caster.y, (short)(caster.z-1), false, caster);
                        } else if(WorldScreen.atkHeld && !world.isPositionEmpty(newPos)) {
                            casterData.put("LastHitPos", newPos);
                            if(!casterData.containsKey("FirstHitTime")) {
                                casterData.put("FirstHitTime", currentTick);
                            }

                            if(currentTick-casterData.getDouble("FirstHitTime") > playerMeleeRate) {
                                posCube = newPosList.get(newPosList.size()-1);
                                playerAbility.performCubeDamageEvents(posCube, playerMeleeDamage);

                                if(posCube.getHealth() <= 0) {
                                    playerAbility.performCubeKillEvents();
                                }
                            }
                        }
                    } else if(input == keys.auxAttackUp) {
                        newPos = pos+world.area;
                        newPosList = world.cubes.get(newPos);

                        if(!world.isPositionEmpty(newPos)) {
                            casterData.put("LastHitPos", newPos);
                            if(!casterData.containsKey("FirstHitTime")) {
                                casterData.put("FirstHitTime", currentTick);
                            }

                            if(currentTick-casterData.getDouble("FirstHitTime") > playerMeleeRate) {
                                posCube = newPosList.get(newPosList.size()-1);
                                playerAbility.performCubeDamageEvents(posCube, playerMeleeDamage);

                                if(posCube.getHealth() <= 0) {
                                    playerAbility.performCubeKillEvents();
                                }
                            }
                        }
                    } else if(input == keys.auxAttackDown) {
                        newPos = pos-world.area;
                        newPosList = world.cubes.get(newPos);

                        if(!world.isPositionEmpty(newPos)) {
                            casterData.put("LastHitPos", newPos);
                            if(!casterData.containsKey("FirstHitTime")) {
                                casterData.put("FirstHitTime", currentTick);
                            }

                            if(currentTick-casterData.getDouble("FirstHitTime") > playerMeleeRate) {
                                posCube = newPosList.get(newPosList.size()-1);
                                playerAbility.performCubeDamageEvents(posCube, playerMeleeDamage);

                                if(posCube.getHealth() <= 0) {
                                    playerAbility.performCubeKillEvents();
                                }
                            }
                        }
                    } else if(input == '`') { //Insert debug stuff here.
                        //System.out.println("FPS: " + Game.getInstance().getFps());
                        //System.out.println("TPS: " + Game.getInstance().getTps());
                    } else {
                        ability.hiddenData[0] = 0; //Hit status
                        if(casterData.containsKey("FirstHitTime")) {
                            casterData.removeDouble("FirstHitTime");
                        }
                    }
                    return input;
                },
                new ArrayList<>(List.of(
                        new PlayerAnimation()
                )));
        hiddenData = new double[]{0};
        playerMayRemove = false;
        common = true;
    }

    private void performCubeDamageEvents(Cube toDamage, int damage) {
        toDamage.damage(damage, cubeCaster, false);
        if(cubeCaster.customData.containsKey("FirstHitTime")) {
            cubeCaster.customData.removeDouble("FirstHitTime");
        }
    }

    private void performCubeKillEvents() {
        Game.getInstance().getAudioManager().queueForcedSound(AudioType.MISC, "player_destroy.wav");
        if(cubeCaster.customData.containsKey("FirstHitTime")) {
            cubeCaster.customData.removeDouble("FirstHitTime");
        }
    }
}
