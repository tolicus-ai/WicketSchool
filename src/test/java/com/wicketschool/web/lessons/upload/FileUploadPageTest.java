package com.wicketschool.web.lessons.upload;

import com.wicketschool.TestData;
import com.wicketschool.domain.UploadedFile;
import com.wicketschool.service.FileStorageService;
import com.wicketschool.service.UserService;
import com.wicketschool.web.AbstractWicketTest;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.util.file.File;
import org.apache.wicket.util.tester.FormTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FileUploadPageTest extends AbstractWicketTest {

    @Autowired
    private UserService userService;

    @Autowired
    private FileStorageService fileStorageService;

    @TempDir
    Path tempDir;

    private Long userId;

    /** A fresh member per test, so the file list starts empty. */
    @BeforeEach
    void signInAsNewMember() {
        String username = TestData.uniqueUsername("files");
        userId = userService.register(username, "File Tester", "files@example.com", "secret-123").getId();
        signIn(username, "secret-123");
        tester.startPage(FileUploadPage.class);
        tester.assertRenderedPage(FileUploadPage.class);
    }

    @Test
    void startsWithAnEmptyList() {
        tester.assertVisible("fileList:empty");
        tester.assertLabel("uploadForm:maxSize", "64KB");
    }

    @Test
    void uploadedFileIsStoredAndListed() throws IOException {
        upload("hello.txt", "Hello, Wicket!", "greeting");

        tester.assertNoErrorMessage();
        assertThat(successMessages()).containsExactly("Uploaded 'hello.txt' (14 bytes).");
        List<UploadedFile> files = fileStorageService.findByOwner(userId);
        assertThat(files).singleElement().satisfies(file -> {
            assertThat(file.getOriginalName()).isEqualTo("hello.txt");
            assertThat(file.getDescription()).isEqualTo("greeting");
            assertThat(file.getSizeBytes()).isEqualTo(14);
        });
        tester.assertLabel("fileList:files:0:name", "hello.txt");
        tester.assertInvisible("fileList:empty");
    }

    @Test
    void downloadStreamsTheFileAsAnAttachment() throws IOException {
        upload("notes.txt", "Remember the milk", null);

        tester.clickLink("fileList:files:0:download");

        assertThat(new String(tester.getLastResponse().getBinaryContent(), StandardCharsets.UTF_8))
                .isEqualTo("Remember the milk");
        assertThat(tester.getLastResponse().getHeader("Content-Disposition"))
                .contains("attachment").contains("notes.txt");
    }

    @Test
    void deleteRemovesTheFileWithAjax() throws IOException {
        upload("delete-me.txt", "bye", null);
        Path stored = fileStorageService.pathOf(fileStorageService.findByOwner(userId).get(0));

        tester.clickLink("fileList:files:0:delete", true);

        tester.assertComponentOnAjaxResponse("fileList");
        assertThat(fileStorageService.findByOwner(userId)).isEmpty();
        assertThat(stored).doesNotExist();
        ListView<?> files = (ListView<?>) tester.getComponentFromLastRenderedPage("fileList:files");
        assertThat(files.getList()).isEmpty();
    }

    @Test
    void aFileIsRequired() {
        tester.newFormTester("uploadForm").submit();

        assertThat(errorMessages()).containsExactly("'File' is required.");
    }

    @Test
    void tooLargeFilesAreRejected() throws IOException {
        Path big = tempDir.resolve("big.bin");
        Files.write(big, new byte[100 * 1024]); // the tests allow 64 KB

        FormTester form = tester.newFormTester("uploadForm");
        form.setFile("file", new File(big.toFile()), "application/octet-stream");
        form.submit();

        assertThat(errorMessages()).singleElement().asString().contains("too large").contains("64KB");
        assertThat(fileStorageService.findByOwner(userId)).isEmpty();
    }

    @Test
    void membersOnlySeeTheirOwnFiles() throws IOException {
        upload("mine.txt", "private", null);
        tester.assertContains("mine.txt");

        session().signOut();
        signInAsStudent();
        tester.startPage(FileUploadPage.class);

        tester.assertContainsNot("mine.txt");
    }

    private void upload(String fileName, String content, String description) throws IOException {
        Path file = tempDir.resolve(fileName);
        Files.writeString(file, content);

        FormTester form = tester.newFormTester("uploadForm");
        form.setFile("file", new File(file.toFile()), "text/plain");
        if (description != null) {
            form.setValue("description", description);
        }
        form.submit();
    }
}
