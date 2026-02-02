package com.applied;

public class CoffeeMachineService {
	
private final CoffeeMachine coffeeMachine = new CoffeeMachine();
	
	public int prepare(int temp, boolean coffee, boolean milk,PreparationListener listener) throws Exception {
        return coffeeMachine.prepareBeverage(temp, coffee, milk,listener);
    }
	
	public int estimateTime(int temp) {
        return coffeeMachine.estimatedHeatingTime(temp);
    }

}
