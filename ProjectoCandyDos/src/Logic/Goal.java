package Logic;

import Interfaces.Equivalent;

public class Goal {
    private int goal;
    private int counter;
    private Equivalent type;

    public Goal(int amount, Equivalent toDestroyEntityType) {
        goal = amount;
        counter = amount;
        type = toDestroyEntityType;
    }

    /**
     * 
     * @param equivalentList list of {@link Equivalent} to compare ALL of them to
     * {@code this.type}
     */
    public void updateCounter(Equivalent equivalent) {
        if (counter > 0 && type.isEquivalent(equivalent))
            counter--;
    }

    public boolean finished() { return counter <= 0; }
    public int amountMissing() { return counter; }
    public int progress() { return goal - counter; }
    public String typeOfEntity() { return type.getImage(); }
}
