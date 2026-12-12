package com.wicketschool.web.lessons.upload;

import com.wicketschool.domain.UploadedFile;
import com.wicketschool.service.FileStorageService;
import com.wicketschool.web.SchoolSession;
import com.wicketschool.web.base.BootstrapFeedbackPanel;
import com.wicketschool.web.base.EntityModel;
import com.wicketschool.web.base.ValidationCssBehavior;
import com.wicketschool.web.lessons.LessonPage;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.attributes.AjaxCallListener;
import org.apache.wicket.ajax.attributes.AjaxRequestAttributes;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.authroles.authorization.strategies.role.Roles;
import org.apache.wicket.authroles.authorization.strategies.role.annotations.AuthorizeInstantiation;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.form.upload.FileUpload;
import org.apache.wicket.markup.html.form.upload.FileUploadField;
import org.apache.wicket.markup.html.link.DownloadLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.LambdaModel;
import org.apache.wicket.model.LoadableDetachableModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.util.lang.Bytes;
import org.apache.wicket.validation.validator.StringValidator;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Lesson 9: uploading files with a multipart form, listing them, downloading and deleting them.
 * A private page - only signed-in members may open it.
 */
@AuthorizeInstantiation(Roles.USER)
public class FileUploadPage extends LessonPage {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @SpringBean
    private FileStorageService fileStorageService;

    private String description;

    public FileUploadPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        Long ownerId = SchoolSession.get().requireUserId();
        WebMarkupContainer fileList = newFileList("fileList", ownerId);
        add(newUploadForm("uploadForm", ownerId));
        add(fileList);
    }

    private Form<Void> newUploadForm(String id, Long ownerId) {
        FileUploadField fileField = new FileUploadField("file");
        fileField.setRequired(true);

        Form<Void> form = new Form<>(id) {
            @Override
            protected void onSubmit() {
                FileUpload upload = fileField.getFileUpload();
                try {
                    fileStorageService.store(ownerId, upload.getClientFileName(), upload.getContentType(),
                            upload.getInputStream(), description);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                } finally {
                    upload.closeStreams();
                }
                success(getString("upload.success", () -> upload));
                description = null;
            }
        };
        form.setMultiPart(true);                                          // required for file uploads
        form.setMaxSize(Bytes.bytes(fileStorageService.getMaxSizeBytes())); // checked while receiving the request

        form.add(fileField);
        form.add(new Label("maxSize", Bytes.bytes(fileStorageService.getMaxSizeBytes()).toString()));
        form.add(new TextField<>("description", LambdaModel.of(() -> description, value -> description = value))
                .add(StringValidator.maximumLength(255)));
        form.add(new BootstrapFeedbackPanel("feedback", form));
        return ValidationCssBehavior.addTo(form);
    }

    private WebMarkupContainer newFileList(String id, Long ownerId) {
        WebMarkupContainer container = new WebMarkupContainer(id);
        container.setOutputMarkupId(true);

        IModel<List<UploadedFile>> files = LoadableDetachableModel.of(() -> fileStorageService.findByOwner(ownerId));
        container.add(new ListView<>("files", files) {
            @Override
            protected void populateItem(ListItem<UploadedFile> item) {
                // An id-based model per row: a click always targets this file, even if the list changed.
                IModel<UploadedFile> file = new EntityModel<>(item.getModelObject(),
                        fileId -> fileStorageService.findForOwner(fileId, ownerId).orElseThrow());
                item.add(new Label("name", file.map(UploadedFile::getOriginalName)));
                item.add(new Label("description", file.map(UploadedFile::getDescription)));
                item.add(new Label("size", file.map(f -> Bytes.bytes(f.getSizeBytes()).toString())));
                item.add(new Label("type", file.map(UploadedFile::getContentType)));
                item.add(new Label("uploadedAt", file.map(f -> DATE_TIME.format(f.getUploadedAt()))));
                item.add(new DownloadLink("download",
                        file.map(f -> fileStorageService.pathOf(f).toFile()),
                        file.map(UploadedFile::getOriginalName))
                        .setCacheDuration(Duration.ZERO));
                item.add(newDeleteLink("delete", file, ownerId, container));
            }
        });
        container.add(new WebMarkupContainer("empty") {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(files.getObject().isEmpty());
            }
        });
        return container;
    }

    private AjaxLink<UploadedFile> newDeleteLink(String id, IModel<UploadedFile> file, Long ownerId,
                                                 WebMarkupContainer fileList) {
        return new AjaxLink<>(id, file) {
            @Override
            public void onClick(AjaxRequestTarget target) {
                fileStorageService.delete(getModelObject().getId(), ownerId);
                target.add(fileList);
            }

            @Override
            protected void updateAjaxAttributes(AjaxRequestAttributes attributes) {
                super.updateAjaxAttributes(attributes);
                // Ask before deleting. Wicket attaches this through its own (CSP-safe) JavaScript.
                attributes.getAjaxCallListeners().add(
                        new AjaxCallListener().onPrecondition("return confirm('Delete this file?');"));
            }
        };
    }

    @Override
    protected Class<?>[] getSourceClasses() {
        return new Class<?>[]{FileUploadPage.class, FileStorageService.class};
    }
}
