package com.applied;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class CoffeeMachine {
	
	private int maxTea;
	private int maxCoffee;
	
	private int teaCount=0;
	private int coffeeCount=0;
	
	private int baseTemp;
	private int heatPer5DegreeSecs;
	private int coolingSeconds;
	private Properties properties = new Properties();
	
	public CoffeeMachine() {
		InputStream intStream = CoffeeMachine.class.getClassLoader().getResourceAsStream("com/applied/properties.txt");
		try {
			if (intStream != null)
				properties.load(intStream);
		} catch (IOException e) {
		} finally {
			if (intStream != null)
				try {
					intStream.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
		}
		System.out.println("properties are "+properties);
		
		maxTea = Integer.parseInt(properties.getProperty("maxTea"));
		maxCoffee = Integer.parseInt(properties.getProperty("maxCoffee"));
		baseTemp = Integer.parseInt(properties.getProperty("baseTemp"));
		heatPer5DegreeSecs = Integer.parseInt(properties.getProperty("heatPer5DegreeSecs"));
		coolingSeconds = Integer.parseInt(properties.getProperty("coolingSeconds"));
	}



	public synchronized int prepareBeverage(int waterTemp,boolean Coffee,boolean Milk,PreparationListener listener) throws Exception
	{
		int totalTime=0;
		
		log("Prepation of beverage Started");
		updateState(listener, "Preparing...");
		if(coffeeCount>maxCoffee && teaCount>maxTea)
		{
			throw new Exception("Coffee and Tea limit exceeded");
		}
		
		if(Coffee && coffeeCount>maxCoffee)
		{
			throw new Exception("Coffee limit exceeded");
		}
		
		if(!Coffee && teaCount>maxTea)
		{
			throw new Exception("Tea limit exceeded");
		}
		
		
		int heatTime = estimatedHeatingTime(waterTemp);
		
		updateState(listener, "Heating water...");
		log("Heating water");
		Thread.sleep(heatTime*1000);
		
		totalTime+=heatTime;
		
		updateState(listener, Coffee ? "Adding coffee..." : "Adding tea...");
		log(Coffee ? "Adding Coffee":"Adding Tea");
		Thread.sleep(1000);
		totalTime+=1;
		
		if(Milk)
		{
			updateState(listener, "Adding milk...");
			log("Adding milk");
			Thread.sleep(1000);
			totalTime+=1;
		}
		
		updateState(listener, "Adding sugar...");
		log("Adding Sugar");
		Thread.sleep(1000);
		totalTime+=1;
		
		updateState(listener, "Pouring beverage...");
		log("Pouring Beverage");
        Thread.sleep(1000);
        totalTime++;
		
        if(Coffee)
        	coffeeCount++;
        else
        	teaCount++;
        
        updateState(listener, "Product is ready");
        log("Beverage is ready in "+totalTime+" seconds");
                
		return totalTime;
	}
	
	public int estimatedHeatingTime(int waterTemp)
	{
		int heatTemp = waterTemp - baseTemp;
		int heatTime = Math.round(heatTemp/5)*heatPer5DegreeSecs;
		
		return heatTime;
	}
	
	private void log(String msg) {
        System.out.println("[CoffeeMachine] " + msg);
    }
	
	private void updateState(PreparationListener listener, String msg) {
	    if (listener != null) {
	        listener.onStateChange(msg);
	    }
	    System.out.println("[STATE] " + msg);
	}


}
