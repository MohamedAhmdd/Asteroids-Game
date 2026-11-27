package asteroids;

import animation.AbstractAnimation;

public class Ship extends GameObject{
    
        public Ship(AbstractAnimation animation, double x, double y, double dx, double dy){
        super(animation, x, y, dx,dy, new StraightMovement());

        

    }
}
