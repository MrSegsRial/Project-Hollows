package hollow;

/** Heavy locomotion at 20 server ticks per second. Combat timing remains in the entity. */
final class HeavyMotion {
    static final int WINDUP=40, RECOVERY=24, COOLDOWN=120;
    int approach, recovery, cooldown;
    double brakeFrom;
    boolean stopped;

    static double configured(double[] values,int index,double fallback){
        if(index>=values.length || !Double.isFinite(values[index]))return fallback;
        return Math.max(.1,Math.min(24,values[index]));
    }

    static double ease(double from,double to,double u){
        u=Math.max(0,Math.min(1,u));
        return from+(to-from)*u*u*(3-2*u);
    }

    static boolean burst(String clip){
        return clip.equals("walk_to_sprint")||clip.equals("sprint")||clip.equals("sprint_to_charge")
            ||clip.equals("charge")||clip.equals("charge_to_sprint")||clip.equals("sprint_stop");
    }

    static float turn(String clip){
        switch(clip){
            case "charge": case "charge_to_sprint": case "sprint_stop": return 2;
            case "sprint_to_charge": return 4;
            case "sprint": return 7;
            default:return 22;
        }
    }

    // The original speed[] slots remain the charging maxima for old configurations.
    double speed(Ethereal e,int age){
        int index=e.type()==8?1:0;
        double charge=e.speed();
        double sprint=Math.min(charge,configured(HollowConfig.heavySprint,index,index==0?7:6.5));
        double pursuit=Math.min(sprint,configured(HollowConfig.heavyPursuit,index,index==0?2.8:3));
        switch(e.action){
            case "walk":return e.getAttackTarget()==null?e.walkSpeed():pursuit;
            case "walk_to_sprint":return ease(pursuit,sprint,age/24.);
            case "sprint":return sprint;
            case "sprint_to_charge":return ease(sprint,charge,age/16.);
            case "charge":return charge;
            case "charge_to_sprint":return stopped?0:ease(charge,sprint,age/16.);
            case "sprint_stop":return stopped?0:ease(brakeFrom,0,age/20.);
            default:return 0;
        }
    }

    void resetApproach(){ approach=0; }

    void pursue(Ethereal e,double range,boolean visible){
        if(e.ticksExisted<cooldown || !visible || range<14 || e.collidedHorizontally || !e.onGround){
            approach=0;
            return;
        }
        if(range<17 && approach==0)return;
        if(++approach==20)e.species().sound(e,"aggression");
        if(approach>=WINDUP){
            approach=0;
            stopped=false;
            e.play("walk_to_sprint");
        }
    }

    private void brake(Ethereal e,int age){
        brakeFrom=speed(e,age);
        e.play("sprint_stop");
    }

    // True while a committed maneuver owns movement, including the post-stop pause.
    boolean tick(Ethereal e,int age,double range,boolean visible){
        if(e.ticksExisted<recovery){e.change("idle");return true;}
        boolean blocked=e.collidedHorizontally;
        switch(e.action){
            case "walk_to_sprint":
                if(!visible||blocked||range<6)brake(e,age);
                else if(age>=24)e.play("sprint");
                break;
            case "sprint":
                if(!visible||blocked||range<5)brake(e,age);
                else if(age>=18||range<=10)e.play("sprint_to_charge");
                break;
            case "sprint_to_charge":
                if(!visible||blocked)brake(e,age);
                else if(age>=16)e.play("charge");
                break;
            case "charge":
                if(age>=28 || blocked || range<3 || !visible){
                    stopped=blocked || range<3;
                    if(stopped){
                        e.impact(e.getAttackTarget(),3.4,true);
                        e.effects();
                    }
                    e.play("charge_to_sprint");
                }
                break;
            case "charge_to_sprint":
                if(age>=16)brake(e,age);
                break;
            case "sprint_stop":
                if(age>=24){
                    e.play("idle");
                    recovery=e.ticksExisted+RECOVERY;
                    cooldown=recovery+COOLDOWN;
                }
                break;
            default:return false;
        }
        return true;
    }
}
