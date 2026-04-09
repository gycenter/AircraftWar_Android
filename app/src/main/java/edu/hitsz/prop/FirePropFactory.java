package edu.hitsz.prop;

public class FirePropFactory extends AbstractPropFactory {
    @Override
    public FireProp createProp(int locationX, int locationY) {
        return new FireProp(locationX, locationY, 0, 5);
    }
}