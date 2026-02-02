package com.applied;

import java.awt.GridLayout;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class CoffeeMachineGUI extends JFrame{

	private JTextField tempField = new JTextField("100");
	private JTextField estimateField = new JTextField();
	private JTextField stateField = new JTextField();
	private JTextField totalTimeField = new JTextField();

	private JRadioButton coffeeBtn = new JRadioButton("Coffee", true);
	private JRadioButton teaBtn = new JRadioButton("Tea");
	private JCheckBox milkBox = new JCheckBox("With Milk");

	private JButton prepareBtn = new JButton("Prepare");

	private CoffeeMachineService service = new CoffeeMachineService();

	public CoffeeMachineGUI() {
		setTitle("Coffee Machine For You");
		setSize(450, 350);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLayout(new GridLayout(8, 2, 5, 5));

		ButtonGroup bg = new ButtonGroup();
		bg.add(coffeeBtn);
		bg.add(teaBtn);

		estimateField.setEditable(false);
		stateField.setEditable(false);
		totalTimeField.setEditable(false);

		add(new JLabel("Water Temperature:"));
		add(tempField);

		add(new JLabel("Beverage:"));
		JPanel p = new JPanel();
		p.add(coffeeBtn);
		p.add(teaBtn);
		add(p);

		add(new JLabel("With Milk:"));
		add(milkBox);

		add(new JLabel("Estimated Time (sec):"));
		add(estimateField);

		add(new JLabel(""));
		add(prepareBtn);

		add(new JLabel("Preparation State:"));
		add(stateField);

		add(new JLabel("Total Prep Time:"));
		add(totalTimeField);

		tempField.addCaretListener(e -> updateEstimate());

		prepareBtn.addActionListener(e -> prepare());

		updateEstimate();
	}

	private void updateEstimate() {
		try {
			int temp = Integer.parseInt(tempField.getText());
			estimateField.setText(String.valueOf(service.estimateTime(temp)));
		} catch (Exception ignored) {
		}
	}

	private void prepare() {
		prepareBtn.setEnabled(false);
		totalTimeField.setText("");
		stateField.setText("Preparing...");

		new Thread(() -> {
			try {
				int temp = Integer.parseInt(tempField.getText());
				boolean coffee = coffeeBtn.isSelected();
				boolean milk = milkBox.isSelected();

//				stateField.setText("Heating Water...");
				int time = service.prepare(temp, coffee, milk,
						state -> SwingUtilities.invokeLater(() -> stateField.setText(state)));

				SwingUtilities.invokeLater(() -> {
//					stateField.setText("Ready");
					totalTimeField.setText(time + " sec");
					prepareBtn.setEnabled(true);
				});

			} catch (Exception ex) {
				SwingUtilities.invokeLater(() -> {
					JOptionPane.showMessageDialog(this, ex.getMessage());
					prepareBtn.setEnabled(true);
				});
			}
		}).start();
	}

}
