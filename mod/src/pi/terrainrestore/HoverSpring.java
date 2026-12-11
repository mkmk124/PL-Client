package pi.terrainrestore;
/** Stable underdamped spring, independent of render FPS. */
public final class HoverSpring {
 public double value,velocity;
 public void reset(){value=velocity=0;}
 public void step(double target,double dt){
  step(target,dt,23.0,0.46);
 }
 public void step(double target,double dt,double omega,double zeta){
  double a=omega*zeta,b=omega*Math.sqrt(1-zeta*zeta),d=value-target;
  double e=Math.exp(-a*dt),cs=Math.cos(b*dt),sn=Math.sin(b*dt);
  double k=(velocity+a*d)/b;
  value=target+e*(d*cs+k*sn);
  velocity=e*(-a*(d*cs+k*sn)+b*(-d*sn+k*cs));
  if(Math.abs(value-target)<0.0005&&Math.abs(velocity)<0.004){value=target;velocity=0;}
 }
}