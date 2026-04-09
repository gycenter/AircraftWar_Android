package edu.hitsz.prop;

public class BloodPropFactory extends AbstractPropFactory {
    @Override
    public BloodProp createProp(int locationX, int locationY) {
        return new BloodProp(locationX, locationY, 0, 5);
    }
}