package edu.hitsz.prop;

public class BombPropFactory extends AbstractPropFactory {
    @Override
    public BombProp createProp(int locationX, int locationY) {
        return new BombProp(locationX, locationY, 0, 5);
    }
}