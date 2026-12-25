package debris.cube.ability;

import debris.cube.LocalEvent;

import java.util.Arrays;

public class Nomad extends Ability {
    public Nomad() {
        super("nomad", LocalEvent.BeforeThisMoves,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int originalPosition = world.getCubePos(caster);
                    short hiddenDataLength = (short)ability.hiddenData.length;
                    boolean overwrite = hiddenDataLength == (int)ability.customData[0];
                    double[] hiddenDataTemp = new double[overwrite ? (int)ability.customData[0] : hiddenDataLength+1];
                    if(overwrite) {
                        for(int i = 0; i < ability.customData[0]-1; i++) {
                            hiddenDataTemp[i] = ability.hiddenData[i+1];
                        }
                        hiddenDataTemp[hiddenDataLength-1] = originalPosition;
                    } else if(hiddenDataLength >= 0) {
                        System.arraycopy(ability.hiddenData, 0, hiddenDataTemp, 0, hiddenDataLength);
                        hiddenDataTemp[hiddenDataLength] = originalPosition;
                    }

                    ability.hiddenData = hiddenDataTemp;
                    if(Arrays.stream(ability.hiddenData).noneMatch(d -> (int)d == input)) {
                        return input;
                    } else {return originalPosition;}
                });
        hiddenData = new double[]{};
        customData = new double[]{10};
    }

    public Nomad setMemory(short memory) {
        customData[0] = memory;
        return this;
    }
}
