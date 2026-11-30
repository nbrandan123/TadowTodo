package tadow;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class Main {

	private static final String CARD_LOGIN = "login";
	private static final String CARD_MAIN = "main";

	private JFrame frame;
	private JTextField txtLoginUN;
	private JPasswordField txtLoginPW;
	private JLabel lblLoginStatus;
	private JLabel lblUser;
	private JPanel cardLogin;
	private JPanel cardMain;
	private final CardLayout cards = new CardLayout();

	// Model for the lists JList
	private final DefaultListModel<TDList> listModel = new DefaultListModel<>();

	// Model for the tasks JTable (read-only cells)
	private final DefaultTableModel taskModel = new DefaultTableModel(new String[] { "Task", "Due Date", "Status" }, 0) {
		private static final long serialVersionUID = 1L;

		@Override
		public boolean isCellEditable(int row, int column) {
			return false;
		}
	};

	// The Task objects behind the table rows (same order as the rows)
	private final List<Task> currentTasks = new ArrayList<>();

	private JList<TDList> toDoListsView;
	private JTable table;
	private JTextArea detailsArea;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		SQLite.connect();
		EventQueue.invokeLater(() -> {
			try {
				Main window = new Main();
				window.frame.setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}

	/**
	 * Create the application.
	 */
	public Main() {
		initialize();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame("Tadow");
		frame.setBounds(100, 100, 813, 460);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(cards);

		// Both cards are built once; the main card is just reloaded with data after each login
		initLoginCard();
		initMainCard();
		frame.getContentPane().add(cardLogin, CARD_LOGIN);
		frame.getContentPane().add(cardMain, CARD_MAIN);
		cards.show(frame.getContentPane(), CARD_LOGIN);
	}

	// =====================================================================
	// Login card
	// =====================================================================

	/**
	 * Build the login card
	 */
	private void initLoginCard() {
		// Outer panel: a GridBagLayout with a single child and no constraints
		// keeps that child centered as the window is resized.
		cardLogin = new JPanel(new GridBagLayout());

		JPanel form = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(4, 8, 4, 8);

		// Title (spans both columns)
		JLabel lblLoginTitle = new JLabel("Tadow");
		lblLoginTitle.setFont(new Font("Tahoma", Font.PLAIN, 20));
		lblLoginTitle.setHorizontalAlignment(SwingConstants.CENTER);
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.gridwidth = 2;
		gbc.insets = new Insets(0, 8, 24, 8);
		form.add(lblLoginTitle, gbc);

		// Labels
		gbc.gridwidth = 1;
		gbc.insets = new Insets(4, 8, 0, 8);
		gbc.anchor = GridBagConstraints.WEST;

		JLabel lblLoginUN = new JLabel("Username:");
		lblLoginUN.setFont(new Font("Tahoma", Font.PLAIN, 14));
		gbc.gridx = 0;
		gbc.gridy = 1;
		form.add(lblLoginUN, gbc);

		JLabel lblLoginPW = new JLabel("Password:");
		lblLoginPW.setFont(new Font("Tahoma", Font.PLAIN, 14));
		gbc.gridx = 1;
		form.add(lblLoginPW, gbc);

		// Text fields
		gbc.insets = new Insets(0, 8, 16, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;

		txtLoginUN = new JTextField(12);
		gbc.gridx = 0;
		gbc.gridy = 2;
		form.add(txtLoginUN, gbc);

		txtLoginPW = new JPasswordField(12);
		gbc.gridx = 1;
		form.add(txtLoginPW, gbc);

		// Pressing Enter in either box logs in
		txtLoginUN.addActionListener(e -> doLogin());
		txtLoginPW.addActionListener(e -> doLogin());

		// Buttons (stacked, centered, spanning both columns)
		JButton btnLogin = new JButton("Login");
		btnLogin.addActionListener(e -> doLogin());
		btnLogin.setPreferredSize(new Dimension(110, 27));

		JButton btnSignUp = new JButton("Sign Up");
		btnSignUp.addActionListener(e -> doSignUp());
		btnSignUp.setPreferredSize(new Dimension(110, 27));

		gbc.gridx = 0;
		gbc.gridwidth = 2;
		gbc.fill = GridBagConstraints.NONE;
		gbc.anchor = GridBagConstraints.CENTER;
		gbc.insets = new Insets(2, 8, 2, 8);

		gbc.gridy = 3;
		form.add(btnLogin, gbc);
		gbc.gridy = 4;
		form.add(btnSignUp, gbc);

		// Status message
		lblLoginStatus = new JLabel(" ");
		lblLoginStatus.setHorizontalAlignment(SwingConstants.CENTER);
		gbc.gridy = 5;
		gbc.insets = new Insets(12, 8, 0, 8);
		form.add(lblLoginStatus, gbc);

		cardLogin.add(form);
	}

	/**
	 * Attempt to log the user in
	 */
	private void doLogin() {
		String un = txtLoginUN.getText().trim();
		String pw = new String(txtLoginPW.getPassword());

		if (SQLite.login(un, pw)) {
			lblLoginStatus.setText("");
			txtLoginPW.setText("");
			showMainCard();
		} else {
			lblLoginStatus.setText("Login failed! Check your username and password.");
		}
	}

	/**
	 * Attempt to create a new account
	 */
	private void doSignUp() {
		String un = txtLoginUN.getText().trim();
		String pw = new String(txtLoginPW.getPassword());

		if (SQLite.signup(un, pw)) {
			lblLoginStatus.setText("Sign up successful! You can now log in.");
		} else {
			lblLoginStatus.setText("Sign up failed! Name taken or fields empty.");
		}
	}

	/**
	 * Log user out and clear the data from window
	 */
	private void doLogout() {
		SQLite.UserSession.clear();
		listModel.clear();
		taskModel.setRowCount(0);
		currentTasks.clear();
		showDetails(null);
		txtLoginUN.setText("");
		txtLoginPW.setText("");
		lblLoginStatus.setText("");
		cards.show(frame.getContentPane(), CARD_LOGIN);
	}

	/**
	 * Load the user's data into the main card and switch to it.
	 */
	private void showMainCard() {
		lblUser.setText("  Signed in as " + SQLite.UserSession.getUserName());
		refreshLists(-1);
		cards.show(frame.getContentPane(), CARD_MAIN);
	}

	// =====================================================================
	// Data loading
	// =====================================================================

	/**
	 * Method to check which list is selected
	 */
	private TDList getSelectedList() {
		return toDoListsView.getSelectedValue();
	}

	/**
	 * Method to check which task is selected
	 */
	private Task getSelectedTask() {
		int row = table.getSelectedRow();
		return (row >= 0 && row < currentTasks.size()) ? currentTasks.get(row) : null;
	}

	/**
	 * Reload the lists for the logged-in user into the shared list model, then
	 * select the list with the given id (if there is one).
	 */
	public void refreshLists(int reselectId) {
		listModel.clear();
		int select = -1;
		int i = 0;
		for (TDList list : SQLite.getListsForUser(SQLite.UserSession.getUserName())) {
			listModel.addElement(list);
			if (list.getId() == reselectId) {
				select = i;
			}
			i++;
		}
		if (select >= 0) {
			toDoListsView.setSelectedIndex(select);
		} else {
			loadTasks(-1);
		}
	}

	/**
	 * Reload the tasks of the selected list into the table model, then select the
	 * task with the given id (if there is one).
	 */
	private void loadTasks(int reselectId) {
		taskModel.setRowCount(0);
		currentTasks.clear();

		TDList list = getSelectedList();
		if (list != null) {
			for (Task t : SQLite.getTasksForList(list)) {
				currentTasks.add(t);
				taskModel.addRow(new Object[] { t.gettTitle(), t.gettDate(), t.getStatusLabel() });
			}
		}

		int row = -1;
		for (int i = 0; i < currentTasks.size(); i++) {
			if (currentTasks.get(i).getId() == reselectId) {
				row = i;
			}
		}
		if (row >= 0) {
			table.setRowSelectionInterval(row, row);
		} else {
			showDetails(null);
		}
	}

	/**
	 * Fill the Details View with the selected task (or clear it).
	 */
	private void showDetails(Task t) {
		if (t == null) {
			detailsArea.setText("");
			return;
		}
		StringBuilder sb = new StringBuilder();
		sb.append(t.gettTitle()).append("\n\n");
		sb.append("Due: ").append(t.gettDate().isEmpty() ? "none" : t.gettDate()).append('\n');
		sb.append("Status: ").append(t.getStatusLabel()).append('\n');
		if (t.isRep()) {
			sb.append("Repeats: ").append(t.getRepInterval().isEmpty() ? "yes" : t.getRepInterval()).append('\n');
		}
		if (!t.gettDesc().isBlank()) {
			sb.append('\n').append(t.gettDesc());
		}
		detailsArea.setText(sb.toString());
		detailsArea.setCaretPosition(0);
	}

	// =====================================================================
	// Main card
	// =====================================================================

	/**
	 * A header row: a title on the left and small buttons on the right.
	 * Lives outside the scroll pane, because a JTable puts its own column
	 * header into its scroll pane and would replace this one.
	 */
	private JPanel buildHeader(String title, JButton... buttons) {
		JPanel head = new JPanel(new BorderLayout(6, 0));
		head.setBorder(new EmptyBorder(2, 6, 2, 4));
		head.add(new JLabel(title), BorderLayout.WEST);

		JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 3, 0));
		for (JButton b : buttons) {
			b.setMargin(new Insets(2, 6, 2, 6));
			b.setFocusable(false);
			btns.add(b);
		}
		head.add(btns, BorderLayout.EAST);
		return head;
	}

	/**
	 * Build the main card
	 */
	private void initMainCard() {
		cardMain = new JPanel();
		cardMain.setLayout(new BorderLayout(0, 0));

		JPanel gridpanel = new JPanel();
		cardMain.add(gridpanel, BorderLayout.CENTER);
		gridpanel.setLayout(new GridLayout(1, 3, 0, 0));

		// ---------- Left: lists ----------
		toDoListsView = new JList<>(listModel);
		toDoListsView.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		toDoListsView.addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				loadTasks(-1);
			}
		});

		JButton btnNewList = new JButton("+");
		btnNewList.setToolTipText("New list");
		btnNewList.addActionListener(e -> {
			NewListPopup nlp = new NewListPopup(frame, null, saved -> refreshLists(saved.getId()));
			nlp.setVisible(true);
		});

		JButton btnEditList = new JButton("Edit");
		btnEditList.addActionListener(e -> {
			TDList list = getSelectedList();
			if (list == null) {
				JOptionPane.showMessageDialog(frame, "Select a list first.");
				return;
			}
			NewListPopup nlp = new NewListPopup(frame, list, saved -> refreshLists(saved.getId()));
			nlp.setVisible(true);
		});

		JButton btnDelList = new JButton("Delete");
		btnDelList.addActionListener(e -> {
			TDList list = getSelectedList();
			if (list == null) {
				JOptionPane.showMessageDialog(frame, "Select a list first.");
				return;
			}
			int answer = JOptionPane.showConfirmDialog(frame,
					"Delete \"" + list.getlTitle() + "\" and all of its tasks?", "Delete list",
					JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (answer == JOptionPane.YES_OPTION) {
				if (SQLite.deleteList(list)) {
					refreshLists(-1);
				} else {
					JOptionPane.showMessageDialog(frame, "Could not delete the list.");
				}
			}
		});

		JPanel leftPanel = new JPanel(new BorderLayout());
		leftPanel.add(buildHeader("To Do Lists", btnNewList, btnEditList, btnDelList), BorderLayout.NORTH);
		leftPanel.add(new JScrollPane(toDoListsView), BorderLayout.CENTER);
		gridpanel.add(leftPanel);

		// ---------- Center: tasks ----------
		table = new JTable(taskModel);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				showDetails(getSelectedTask());
			}
		});
		// Completed tasks are gray, overdue tasks are red
		table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
				if (!isSelected) {
					Color fg = t.getForeground();
					if (row < currentTasks.size()) {
						Task task = currentTasks.get(row);
						if (task.gettStat() == Task.COMPLETED) {
							fg = Color.GRAY;
						} else if (task.isOverdue()) {
							fg = new Color(180, 0, 0);
						}
					}
					c.setForeground(fg);
				}
				return c;
			}
		});

		JButton btnNewTask = new JButton("+");
		btnNewTask.setToolTipText("New task");
		btnNewTask.addActionListener(e -> {
			TDList list = getSelectedList();
			if (list == null) {
				JOptionPane.showMessageDialog(frame, "Select a list first.");
				return;
			}
			NewTaskPopup ntp = new NewTaskPopup(frame, list, null, saved -> loadTasks(saved.getId()));
			ntp.setVisible(true);
		});

		JButton btnEditTask = new JButton("Edit");
		btnEditTask.addActionListener(e -> {
			Task task = getSelectedTask();
			if (task == null) {
				JOptionPane.showMessageDialog(frame, "Select a task first.");
				return;
			}
			NewTaskPopup ntp = new NewTaskPopup(frame, getSelectedList(), task, saved -> loadTasks(saved.getId()));
			ntp.setVisible(true);
		});

		JButton btnDoneTask = new JButton("Done");
		btnDoneTask.setToolTipText("Mark the task complete (or not complete)");
		btnDoneTask.addActionListener(e -> {
			Task task = getSelectedTask();
			if (task == null) {
				JOptionPane.showMessageDialog(frame, "Select a task first.");
				return;
			}
			task.settStat(task.gettStat() == Task.COMPLETED ? Task.NOT_STARTED : Task.COMPLETED);
			if (!SQLite.updateTask(task)) {
				JOptionPane.showMessageDialog(frame, "Could not update the task.");
			}
			loadTasks(task.getId());
		});

		JButton btnDelTask = new JButton("Delete");
		btnDelTask.addActionListener(e -> {
			Task task = getSelectedTask();
			if (task == null) {
				JOptionPane.showMessageDialog(frame, "Select a task first.");
				return;
			}
			int answer = JOptionPane.showConfirmDialog(frame, "Delete \"" + task.gettTitle() + "\"?",
					"Delete task", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (answer == JOptionPane.YES_OPTION) {
				if (!SQLite.deleteTask(task)) {
					JOptionPane.showMessageDialog(frame, "Could not delete the task.");
				}
				loadTasks(-1);
			}
		});

		JPanel centerPanel = new JPanel(new BorderLayout());
		centerPanel.add(buildHeader("Tasks", btnNewTask, btnEditTask, btnDoneTask, btnDelTask), BorderLayout.NORTH);
		centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);
		gridpanel.add(centerPanel);

		// ---------- Right: details ----------
		detailsArea = new JTextArea();
		detailsArea.setEditable(false);
		detailsArea.setLineWrap(true);
		detailsArea.setWrapStyleWord(true);
		detailsArea.setMargin(new Insets(6, 6, 6, 6));

		JPanel rightPanel = new JPanel(new BorderLayout());
		rightPanel.add(buildHeader("Details View"), BorderLayout.NORTH);
		rightPanel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
		gridpanel.add(rightPanel);

		// ---------- Top bar ----------
		JToolBar toolBar = new JToolBar();
		toolBar.setFloatable(false);
		lblUser = new JLabel("");
		toolBar.add(lblUser);
		toolBar.add(javax.swing.Box.createHorizontalGlue());
		JButton btnLogout = new JButton("Logout");
		JButton btnDeleteUser = new JButton("Delete Account");
		btnLogout.addActionListener(e -> doLogout());
		btnDeleteUser.addActionListener(e -> {
			String currentUser = SQLite.UserSession.getUserName();
			int answer = JOptionPane.showConfirmDialog(frame,
					"Delete \"" + currentUser + "\" and all of its data?", "Delete list",
					JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (answer == JOptionPane.YES_OPTION) {
				if (SQLite.deleteUser(currentUser)) {
					SQLite.UserSession.clear();
					listModel.clear();
					taskModel.setRowCount(0);
					currentTasks.clear();
					showDetails(null);
					txtLoginUN.setText("");
					txtLoginPW.setText("");
					lblLoginStatus.setText("Account successfully deleted.");
					cards.show(frame.getContentPane(), CARD_LOGIN);
				} else {
					JOptionPane.showMessageDialog(frame, "Could not remove your account.");
				}
			}
		});
		toolBar.add(btnDeleteUser);;
		toolBar.add(btnLogout);
		cardMain.add(toolBar, BorderLayout.NORTH);
	}

	/**
	 * For debugging
	 */
	public JFrame getFrame() {
		return frame;
	}

	/**
	 * For debugging
	 */
	public JTextField getTxtLoginUN() {
		return txtLoginUN;
	}

	/**
	 * For debugging
	 */
	public JPasswordField getTxtLoginPW() {
		return txtLoginPW;
	}

	/**
	 * For debugging
	 */
	public JPanel getCardLogin() {
		return cardLogin;
	}

	/**
	 * For debugging
	 */
	public JPanel getCardMain() {
		return cardMain;
	}
}