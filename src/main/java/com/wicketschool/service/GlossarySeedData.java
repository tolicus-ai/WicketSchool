package com.wicketschool.service;

import com.wicketschool.domain.GlossaryCategory;
import com.wicketschool.domain.GlossaryEntry;

import java.util.List;

import static com.wicketschool.domain.GlossaryCategory.AJAX;
import static com.wicketschool.domain.GlossaryCategory.COMPONENT;
import static com.wicketschool.domain.GlossaryCategory.CORE;
import static com.wicketschool.domain.GlossaryCategory.FORM;
import static com.wicketschool.domain.GlossaryCategory.MODEL;
import static com.wicketschool.domain.GlossaryCategory.REPEATER;
import static com.wicketschool.domain.GlossaryCategory.SECURITY;
import static com.wicketschool.domain.GlossaryCategory.TESTING;

/** The initial content of the Wicket glossary. */
final class GlossarySeedData {

    private static final String W = "org.apache.wicket.";

    private GlossarySeedData() {
    }

    static List<GlossaryEntry> entries() {
        return List.of(
                // --- core ---
                e("WebApplication", CORE, W + "protocol.http.WebApplication",
                        "Entry point of every Wicket application: defines the home page, mounts URLs and configures settings in init()."),
                e("WebPage", CORE, W + "markup.html.WebPage",
                        "A component that renders a whole HTML document. Every page has a Java class and an HTML template with the same name."),
                e("Component", CORE, W + "Component",
                        "Base class of everything rendered by Wicket. Each component is bound to a tag in the markup via wicket:id."),
                e("MarkupContainer", CORE, W + "MarkupContainer",
                        "A component that can hold child components, mirroring the nesting of tags in the markup."),
                e("Session", CORE, W + "Session",
                        "Server-side state of one user: locale, feedback messages, authentication and the store of visited pages."),
                e("RequestCycle", CORE, W + "request.cycle.RequestCycle",
                        "Processes a single HTTP request: resolves the request handler, runs listeners and renders the response."),
                e("PageParameters", CORE, W + "request.mapper.parameter.PageParameters",
                        "Named and indexed parameters of a bookmarkable page, taken from the URL path or query string."),
                e("Behavior", CORE, W + "behavior.Behavior",
                        "A plug-in for components: modifies tags, contributes CSS/JavaScript or reacts to events without subclassing."),
                e("AttributeModifier", CORE, W + "AttributeModifier",
                        "Behavior that sets, appends or removes an HTML attribute (e.g. a CSS class) at render time."),
                e("ResourceReference", CORE, W + "request.resource.ResourceReference",
                        "Points to a CSS, JavaScript, image or other resource that Wicket serves, usually packaged next to a class."),
                // --- components ---
                e("Label", COMPONENT, W + "markup.html.basic.Label",
                        "Renders the (HTML-escaped) string value of its model as the body of a tag."),
                e("Link", COMPONENT, W + "markup.html.link.Link",
                        "A stateful link that calls onClick() on the server when clicked."),
                e("BookmarkablePageLink", COMPONENT, W + "markup.html.link.BookmarkablePageLink",
                        "A stateless link to a page class with optional PageParameters - produces a clean, bookmarkable URL."),
                e("ExternalLink", COMPONENT, W + "markup.html.link.ExternalLink",
                        "A link to any URL outside the application."),
                e("Image", COMPONENT, W + "markup.html.image.Image",
                        "Renders an img tag whose src points to a ResourceReference."),
                e("Panel", COMPONENT, W + "markup.html.panel.Panel",
                        "A reusable group of components with its own markup file, enclosed in wicket:panel."),
                e("Fragment", COMPONENT, W + "markup.html.panel.Fragment",
                        "Like a panel, but its markup is defined inline in the parent's markup with wicket:fragment."),
                e("Border", COMPONENT, W + "markup.html.border.Border",
                        "Wraps its body with decorating markup, e.g. a card or a box around arbitrary content."),
                e("WebMarkupContainer", COMPONENT, W + "markup.html.WebMarkupContainer",
                        "A plain container: groups children, toggles visibility or serves as an AJAX update target."),
                e("FeedbackPanel", COMPONENT, W + "markup.html.panel.FeedbackPanel",
                        "Displays info, success, warning and error messages, for example validation errors."),
                // --- models ---
                e("IModel", MODEL, W + "model.IModel",
                        "The model interface: a component asks its model for the object to render. Since Wicket 8 it is a functional interface."),
                e("Model", MODEL, W + "model.Model",
                        "The simplest model: holds a serializable object."),
                e("PropertyModel", MODEL, W + "model.PropertyModel",
                        "Reads and writes a property of an object using a property expression such as \"address.city\"."),
                e("CompoundPropertyModel", MODEL, W + "model.CompoundPropertyModel",
                        "Lets child components use their wicket:id as the property expression - ideal for forms."),
                e("LambdaModel", MODEL, W + "model.LambdaModel",
                        "A type-safe model built from getter and setter method references."),
                e("LoadableDetachableModel", MODEL, W + "model.LoadableDetachableModel",
                        "Loads its object once per request and forgets it at the end, so only an id is stored in the session."),
                e("StringResourceModel", MODEL, W + "model.StringResourceModel",
                        "A localized text from a .properties file, optionally with parameters."),
                // --- forms ---
                e("Form", FORM, W + "markup.html.form.Form",
                        "Processes submitted input: conversion, validation, model update and finally onSubmit()."),
                e("TextField", FORM, W + "markup.html.form.TextField",
                        "A single-line text input that converts its input to the model type."),
                e("PasswordTextField", FORM, W + "markup.html.form.PasswordTextField",
                        "A password input that never renders its value back to the browser."),
                e("DropDownChoice", FORM, W + "markup.html.form.DropDownChoice",
                        "A select box; choices and their labels come from a list and an IChoiceRenderer."),
                e("CheckBox", FORM, W + "markup.html.form.CheckBox",
                        "A checkbox bound to a Boolean model."),
                e("FileUploadField", FORM, W + "markup.html.form.upload.FileUploadField",
                        "A file input; the form must be multipart to receive the uploaded bytes."),
                e("IValidator", FORM, W + "validation.IValidator",
                        "Validates the converted value of a single form component."),
                e("EqualPasswordInputValidator", FORM, W + "markup.html.form.validation.EqualPasswordInputValidator",
                        "A form validator that checks that two password fields contain the same value."),
                // --- repeaters ---
                e("RepeatingView", REPEATER, W + "markup.repeater.RepeatingView",
                        "Repeats its markup once per child; you add the children yourself with newChildId()."),
                e("ListView", REPEATER, W + "markup.html.list.ListView",
                        "Repeats its markup once per element of a java.util.List."),
                e("DataView", REPEATER, W + "markup.repeater.data.DataView",
                        "A pageable repeater fed by an IDataProvider - loads only the rows of the current page."),
                e("DataTable", REPEATER, W + "extensions.markup.html.repeater.data.table.DataTable",
                        "A complete table with columns, sortable headers and navigation toolbars."),
                e("PagingNavigator", REPEATER, W + "markup.html.navigation.paging.PagingNavigator",
                        "Renders first/previous/page numbers/next/last links for any pageable component."),
                // --- ajax ---
                e("AjaxLink", AJAX, W + "ajax.markup.html.AjaxLink",
                        "A link that calls onClick(AjaxRequestTarget) without reloading the page."),
                e("AjaxButton", AJAX, W + "ajax.markup.html.form.AjaxButton",
                        "Submits its form with AJAX; onSubmit and onError receive an AjaxRequestTarget."),
                e("AjaxRequestTarget", AJAX, W + "ajax.AjaxRequestTarget",
                        "Collects the components to re-render and JavaScript to run in the AJAX response."),
                e("AjaxFormComponentUpdatingBehavior", AJAX, W + "ajax.form.AjaxFormComponentUpdatingBehavior",
                        "Sends the value of one form component to the server when a JavaScript event fires."),
                e("AjaxSelfUpdatingTimerBehavior", AJAX, W + "ajax.AjaxSelfUpdatingTimerBehavior",
                        "Re-renders a component periodically, e.g. a clock or a progress display."),
                e("AjaxLazyLoadPanel", AJAX, W + "extensions.ajax.markup.html.AjaxLazyLoadPanel",
                        "Renders a placeholder first and replaces it with the real (expensive) content via AJAX."),
                e("ModalDialog", AJAX, W + "extensions.ajax.markup.html.modal.ModalDialog",
                        "A dialog displayed above the page; open and close it with an AjaxRequestTarget."),
                // --- security ---
                e("AuthenticatedWebApplication", SECURITY, W + "authroles.authentication.AuthenticatedWebApplication",
                        "Application base class that wires in a sign-in page, a session class and role-based authorization."),
                e("AuthenticatedWebSession", SECURITY, W + "authroles.authentication.AuthenticatedWebSession",
                        "Session base class: implement authenticate() and getRoles()."),
                e("AuthorizeInstantiation", SECURITY, W + "authroles.authorization.strategies.role.annotations.AuthorizeInstantiation",
                        "Annotation restricting who may create (and therefore see) a page or component."),
                e("AuthorizeAction", SECURITY, W + "authroles.authorization.strategies.role.annotations.AuthorizeAction",
                        "Annotation restricting the RENDER or ENABLE action of a component to certain roles."),
                e("ContentSecurityPolicySettings", SECURITY, W + "csp.ContentSecurityPolicySettings",
                        "Configures the Content-Security-Policy header; Wicket adds nonces to its own scripts and styles."),
                // --- testing ---
                e("WicketTester", TESTING, W + "util.tester.WicketTester",
                        "Runs pages and components in a simulated servlet environment - no browser, no server."),
                e("FormTester", TESTING, W + "util.tester.FormTester",
                        "Fills in and submits a form inside a WicketTester test."),
                e("TagTester", TESTING, W + "util.tester.TagTester",
                        "Inspects the rendered HTML of a single tag: attributes, body, children.")
        );
    }

    private static GlossaryEntry e(String name, GlossaryCategory category, String className, String description) {
        return new GlossaryEntry(name, category, className, description);
    }
}
