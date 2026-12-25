package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.content.ArrowEast;
import debris.cube.content.ArrowNorth;
import debris.cube.content.ArrowSouth;
import debris.cube.content.ArrowWest;
import debris.world.CreationType;
import debris.world.World;
import debris.world.event.WorldEvent;

import java.util.ArrayList;
import java.util.List;

public class Archery extends Ability {
    public Archery() {
        super("archery", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    int casterPos = world.getCubePos(caster);
                    List<Cube> cubesHere = world.cubes.get(casterPos);
                    if(ability.customData[0] >= ability.customData[1] && (cubesHere == null || cubesHere.size() < world.MAXIMUM_4D)) {
                        ability.customData[0] = 0;




                        //Attain valid firing directions.
                        byte[] directions = new byte[]{-1, 1, -8, 8};
                        boolean[] validDirections = new boolean[4];
                        for(int i = 0; i < directions.length; i++) {
                            validDirections[i] = ((Archery)ability).isDirectionValid(world, caster.x, caster.y, caster.z, directions[i]);
                        }

                        //Determine if Necrosis will be added to arrows.
                        boolean addNecrosis = false;
                        String charge = "Charge";
                        double formerCharge = caster.customData.getDouble(charge);

                        if(formerCharge >= ability.customData[3]) {
                            caster.customData.put(charge, formerCharge-ability.customData[3]);
                            addNecrosis = true;
                        }

                        //Setup Arrows
                        List<Cube> arrows = new ArrayList<>();
                        //Left Arrow
                        if(validDirections[0]) {arrows.add(new ArrowWest());}
                        if(validDirections[1]) {arrows.add(new ArrowEast());}
                        if(validDirections[2]) {arrows.add(new ArrowSouth());}
                        if(validDirections[3]) {arrows.add(new ArrowNorth());}

                        //Add Necrosis.
                        if(addNecrosis) {
                            for(Cube arrow : arrows) {
                                arrow.appendPreInitAbility(new Necrotic().setNecrosis(ability.customData[2]));
                            }
                        }

                        //Create Arrows.
                        for(Cube arrow : arrows) {
                            world.createCube(arrow, casterPos, false, caster, CreationType.CUBE);
                        }
                    }
                    return input;
                });
        customData = new double[]{0, Game.second, 1, 0.5, 3};
        addComplement(new Wirable().setCapacity(customData[4]));
    }

    public Archery setTicksUntilArrow(short ticksUntilArrow) {
        customData[1] = ticksUntilArrow;
        return this;
    }

    public Archery setNecrosis(short necrosis) {
        customData[2] = necrosis;
        return this;
    }

    public Archery setChargeCostForNecrosis(short chargeCost) {
        customData[3] = chargeCost;
        return this;
    }

    public Archery setCapacity(short chargeCapacity) {
        customData[4] = chargeCapacity;
        complements.get(0).customData[0] = chargeCapacity;
        return this;
    }

    private boolean isDirectionValid(World world, short casterX, short casterY, short casterZ, short iterator) {
        boolean valid = false;
        byte wLength = world.size;
        int casterPos = world.toMap(casterX, casterY, casterZ);


        List<Cube> posCubes;
        for(int i = casterPos+iterator; AbilityMethods.isSpillSafe(world, i-iterator, iterator); i += iterator) {
            posCubes = world.cubes.get(i);
            if(posCubes == null || posCubes.isEmpty()) {
                continue;
            } else {
                for(Cube cube : posCubes) {
                    if(cube.opaque && !AbilityMethods.isAlly(cubeCaster, cube)) {
                        valid = true;
                        break;
                    }
                }
            }
        }

        return valid;
    }
}
