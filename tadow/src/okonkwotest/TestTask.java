package okonkwotest;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import org.junit.jupiter.api.Test;

import tadow.Task;

/**
 * A test class for {@code Task}
 * <p>Comments, documentation, and code generated in part by GitHub Copilot</p>
 * @author Taj Okonkwo
 * @version 0.1
 */
class TestTask {

	/**
	 * Test the constructor
	 */
	@Test
	void testTask() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Assert that the status is 0
		assertEquals(0, task.gettStat(), "Status not zero");
	}
	
	void testParseDate() {
		// 1. Assert that an empty date is parsed as null
		assertNull(Task.parseDate(""), "Date not null");
	}
	
	void testIsValidDate() {
		// 1. Assert that a known-correct date is valid
		assertTrue(Task.isValidDate("01/01/2000"), "Date not valid");
		
		// 2. Assert that a known-incorrect date is invalid
		assertFalse(Task.isValidDate("02/30/2000"), "Date valid");
	}
	
	void testNormalizeDate() {
		// 1. Assert that an unnormalized date is normalized correctly
		assertEquals("01/01/2000", Task.normalizeDate("1/1/2000"), "Date not normalized");
		
		// 2. Assert that a normalized date is unchanged
		assertEquals("01/01/2000", Task.normalizeDate("01/01/2000"), "Date not normalized");
	}
	
	void testIsOverdue() {
		// 1. Instantiate task with overdue date
		Task task = new Task("Test Task");
		task.settDate("01/01/2000");
		
		// 2. Assert that the task is overdue
		assertFalse(task.isOverdue(), "Task in the past is not overdue");
		
		// 3. Set the date to a future date
		task.settDate("01/01/3000");
		
		// 4. Assert that the task is not overdue
		assertFalse(task.isOverdue(), "Task in the future is overdue");
		
		// 5. Set the date to today
		Calendar cal = Calendar.getInstance();
		Date today = cal.getTime();
		String todayStr = String.format("%02d/%02d/%04d", cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.YEAR));
		task.settDate(todayStr);
		
		// 6. Assert that the task is not overdue
		assertFalse(task.isOverdue(), "Task in the present is overdue");
	}
	
	void testGetStatusLabel() {
		// 1. Assert that a completed task returns "Completed"
		Task task = new Task("Test Task");
		task.settStat(Task.COMPLETED);
		assertEquals("Completed", task.getStatusLabel(), "Status label for completed task is not 'Completed'");
		
		// 2. Assert that an overdue task returns "Overdue"
		task.settStat(Task.NOT_STARTED);
		task.settDate("01/01/2000");
		assertEquals("Overdue", task.getStatusLabel(), "Status label for overdue task is not 'Overdue'");
	
		// 3. Assert that a not started task returns "Not Started"
		task.settStat(Task.NOT_STARTED);
		task.settDate("01/01/3000");
		assertEquals("Not Started", task.getStatusLabel(), "Status label for not-started task is not 'Not Started'");
	}

	@Test
	void testGettTitle() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Assert that the title is correct from the constructor
		assertEquals("Test Task", task.gettTitle(), "Title not as assigned");
	}

	@Test
	void testSettTitle() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Set new title
		task.settTitle("Test Task 2");
		
		// 2. Assert that the title is correct from the constructor
		assertEquals("Test Task 2", task.gettTitle(), "Title not as assigned");
	}

	@Test
	void testGettDesc() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Set new description
		task.settDesc("This is a test task.");
		
		// 2. Assert that the description is correct from the constructor
		assertEquals("This is a test task.", task.gettDesc(), "Description not as assigned");
	}

	@Test
	void testSettDesc() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Set new description
		task.settDesc("This is a test task.");
		
		// 2. Assert that the description is correct from the constructor
		assertEquals("This is a test task.", task.gettDesc(), "Description not as assigned");
	}

	@Test
	void testGettDate() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Assert that the date of the task is set
		assertNotNull(task.gettDate(), "Date unassigned");
	}

	@Test
	void testSettDate() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Set to new date
		String myDate = "01/01/2000";
		task.settDate(myDate);
		
		// 2. Assert that the date is set
		assertEquals(myDate, task.gettDate(), "Date not as assigned");
	}

	@Test
	void testGettStat() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Assert that status is default
		assertEquals(0, task.gettStat(), "Status not 0");
	}

	@Test
	void testSettStat() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Set new status
		task.settStat(1);
		
		// 3. Assert that status is the new status
		assertEquals(1, task.gettStat(), "Status not as assigned");
	}

	@Test
	void testIsRep() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Assert that repetition status is default
		assertEquals(false, task.isRep(), "Repetition not default");
	}

	@Test
	void testSetRep() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Invert repetition status
		task.setRep(true);
		
		// 2. Assert that repetition status is new
		assertEquals(true, task.isRep(), "Repetition not as assigned");
	}
	
	@Test
	void testGetRepInterval() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Assert that repetition interval is default
		assertEquals("", task.getRepInterval(), "Repetition interval not default");
	}
	
	@Test
	void testSetRepInterval() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Set new repetition interval
		String myDate = "3 days";
		task.setRepInterval(myDate);
		
		// 3. Assert that repetition interval is new
		assertEquals(myDate, task.getRepInterval(), "Repetition interval not as assigned");
	}

	@Test
	void testGettComments() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Assert that comments are default
		assertNotNull(task.gettComments(), "Comments not default");
	}

	@Test
	void testSettComments() {
		// 1. Instantiate task
		Task task = new Task("Test Task");
		
		// 2. Set new comments
		ArrayList<String> myComments = new ArrayList<String>();
		myComments.add("This is a test comment.");
		task.settComments(myComments);
		
		// 3. Assert that comments are new
		assertEquals(myComments, task.gettComments(), "Comments not as assigned");
	}

}
