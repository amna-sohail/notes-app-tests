package com.notes.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/**
 * 20 Selenium test cases for the Student Notes web app (runs in headless Chrome).
 */
public class NotesAppTest extends BaseTest {

    // ---------- Pages and navigation ----------

    @Test
    @DisplayName("TC01 - Home page loads with the correct title")
    void tc01_homePageLoads() {
        open("/");
        assertTrue(driver.getTitle().contains("Student Notes"));
        assertEquals("My Notes", byId("page-heading").getText());
    }

    @Test
    @DisplayName("TC02 - Navbar shows Home, Add Note and About links")
    void tc02_navbarLinksVisible() {
        open("/");
        assertTrue(byId("nav-home").isDisplayed());
        assertTrue(byId("nav-add").isDisplayed());
        assertTrue(byId("nav-about").isDisplayed());
    }

    @Test
    @DisplayName("TC03 - About link opens the About page")
    void tc03_aboutPageNavigation() {
        open("/");
        byId("nav-about").click();
        wait.until(ExpectedConditions.urlContains("/about"));
        assertEquals("About", byId("page-heading").getText());
        assertTrue(byId("about-text").getText().contains("MySQL"));
    }

    @Test
    @DisplayName("TC04 - Add Note page shows all form fields")
    void tc04_addNoteFormFields() {
        open("/");
        byId("nav-add").click();
        wait.until(ExpectedConditions.urlContains("/notes/new"));
        assertTrue(byId("title").isDisplayed());
        assertTrue(byId("content").isDisplayed());
        assertTrue(byId("category").isDisplayed());
        assertTrue(byId("save-button").isDisplayed());
    }

    @Test
    @DisplayName("TC05 - Unknown page shows 404 message")
    void tc05_notFoundPage() {
        open("/this-page-does-not-exist");
        assertEquals("404 - Page Not Found", byId("page-heading").getText());
        byId("go-home").click();
        assertEquals("My Notes", byId("page-heading").getText());
    }

    // ---------- Create note (saved in MySQL) ----------

    @Test
    @DisplayName("TC06 - Creating a note shows a success message")
    void tc06_createNoteSuccessMessage() {
        createNote(uniqueTitle("Success"), "Checking the success message", "General");
        assertEquals("Note added successfully.", byId("flash-message").getText());
    }

    @Test
    @DisplayName("TC07 - New note appears in the notes list")
    void tc07_createdNoteInList() {
        String title = uniqueTitle("Listed");
        createNote(title, "This note should be in the list", "Study");
        assertTrue(byId("note-list").getText().contains(title));
    }

    @Test
    @DisplayName("TC08 - Note is still there after page reload (stored in database)")
    void tc08_notePersistsAfterReload() {
        String title = uniqueTitle("Persist");
        createNote(title, "Saved in MySQL", "Study");
        driver.navigate().refresh();
        open("/");
        assertTrue(byId("note-list").getText().contains(title));
    }

    @Test
    @DisplayName("TC09 - Total note count goes up by one after adding a note")
    void tc09_noteCountIncreases() {
        open("/");
        int before = noteCount();
        createNote(uniqueTitle("Count"), "Counting notes", "General");
        assertEquals(before + 1, noteCount());
    }

    // ---------- Form validation ----------

    @Test
    @DisplayName("TC10 - Empty title shows 'Title is required.'")
    void tc10_emptyTitleError() {
        createNote("", "Some content", "General");
        assertTrue(byId("error-box").getText().contains("Title is required."));
    }

    @Test
    @DisplayName("TC11 - Empty content shows 'Content is required.'")
    void tc11_emptyContentError() {
        createNote(uniqueTitle("NoContent"), "", "General");
        assertTrue(byId("error-box").getText().contains("Content is required."));
    }

    @Test
    @DisplayName("TC12 - Title longer than 100 characters shows an error")
    void tc12_longTitleError() {
        StringBuilder longTitle = new StringBuilder();
        for (int i = 0; i < 101; i++) {
            longTitle.append('a');
        }
        createNote(longTitle.toString(), "Long title test", "General");
        assertTrue(byId("error-box").getText().contains("100 characters or less"));
    }

    @Test
    @DisplayName("TC13 - Form keeps the typed content when there is an error")
    void tc13_formKeepsValuesOnError() {
        createNote("", "Do not lose this text", "Exam");
        assertEquals("Do not lose this text", byId("content").getAttribute("value"));
        assertEquals("Exam", new Select(byId("category")).getFirstSelectedOption().getText());
    }

    // ---------- View, edit, delete ----------

    @Test
    @DisplayName("TC14 - Note details page shows title, content and category")
    void tc14_viewNoteDetails() {
        String title = uniqueTitle("Details");
        createNote(title, "Detailed content here", "Assignment");
        openNoteFromList(title);
        assertEquals(title, byId("note-title").getText());
        assertEquals("Detailed content here", byId("note-content").getText());
        assertEquals("Assignment", byId("note-category").getText());
    }

    @Test
    @DisplayName("TC15 - Editing a note updates its title")
    void tc15_editNote() {
        String title = uniqueTitle("Before");
        String newTitle = uniqueTitle("After");
        createNote(title, "Will be edited", "General");
        openNoteFromList(title);
        byId("edit-button").click();
        byId("title").clear();
        byId("title").sendKeys(newTitle);
        byId("save-button").click();
        assertEquals("Note updated successfully.", byId("flash-message").getText());
        assertEquals(newTitle, byId("note-title").getText());
    }

    @Test
    @DisplayName("TC16 - Deleting a note removes it from the list")
    void tc16_deleteNote() {
        String title = uniqueTitle("Delete");
        createNote(title, "Will be deleted", "Personal");
        openNoteFromList(title);
        byId("delete-button").click();
        assertEquals("Note deleted successfully.", byId("flash-message").getText());
        assertFalse(driver.getPageSource().contains(title));
    }

    @Test
    @DisplayName("TC17 - Back button on details page returns to home")
    void tc17_backButton() {
        String title = uniqueTitle("Back");
        createNote(title, "Back button test", "General");
        openNoteFromList(title);
        byId("back-button").click();
        assertEquals("My Notes", byId("page-heading").getText());
    }

    // ---------- Search and filter ----------

    @Test
    @DisplayName("TC18 - Search finds a note by its title")
    void tc18_searchFindsNote() {
        String title = uniqueTitle("Searchable");
        createNote(title, "Find me with search", "Study");
        open("/");
        byId("search-input").sendKeys(title);
        byId("search-button").click();
        List<WebElement> items = driver.findElements(By.cssSelector("#note-list .note-item"));
        assertEquals(1, items.size());
        assertTrue(items.get(0).getText().contains(title));
    }

    @Test
    @DisplayName("TC19 - Search with no match shows 'No notes match your search.'")
    void tc19_searchNoResults() {
        open("/");
        byId("search-input").sendKeys("zzz-no-such-note-" + System.currentTimeMillis());
        byId("search-button").click();
        assertEquals("No notes match your search.", byId("empty-message").getText());
    }

    @Test
    @DisplayName("TC20 - Category filter shows only notes from that category")
    void tc20_categoryFilter() {
        String title = uniqueTitle("ExamNote");
        createNote(title, "Exam category note", "Exam");
        open("/");
        new Select(byId("category-filter")).selectByVisibleText("Exam");
        byId("search-button").click();
        assertTrue(byId("note-list").getText().contains(title));
        for (WebElement badge : driver.findElements(By.cssSelector("#note-list .note-category"))) {
            assertEquals("Exam", badge.getText());
        }
    }

    @Test
    @DisplayName("TC21 - Cancel button on the form goes back to home")
    void tc21_cancelButton() {
        open("/notes/new");
        byId("cancel-button").click();
        assertEquals("My Notes", byId("page-heading").getText());
    }
}
