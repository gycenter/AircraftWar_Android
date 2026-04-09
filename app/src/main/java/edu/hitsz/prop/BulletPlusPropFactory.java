package edu.hitsz.prop;

public class BulletPlusPropFactory extends AbstractPropFactory{
    @Override
    public BulletPlusProp createProp(int locationX, int locationY) {
        return new BulletPlusProp(locationX, locationY, 0, 5);
    }
}
