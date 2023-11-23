package GUI;

import java.awt.Component;

public interface GraphicalEntity {

    public void notifyChangeState();
    public void notifyChangePosition();
    public void notifyHint();
    public void setSkipQueue(boolean skipQueue);
    /**
     * {@link java.awt.Container#add}
     */
    public void addComponent(Component component, Object constraints);
}
