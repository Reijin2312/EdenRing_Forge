package paulevs.edenring.interfaces;

public interface EdenPortable {
	int getPortalTimeout();

    void edenArrive(net.minecraft.world.phys.AABB exit, int timeout);
	
	public void setPortalTimeout(int timeout);
}
