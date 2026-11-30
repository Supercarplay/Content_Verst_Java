package content.GUI;

import db.DatabaseMain;
import db.ServiceDB;
import service.Content.ContentElement;
import service.Content.MediaPost;
import service.Content.TextPost;
import service.ContentManager;
import LogPack.Log;

public class CreatePostService {
    private final ContentManager manager;
    private final ServiceDB serviceDB;
    private final DatabaseMain db;

    public CreatePostService(
            ContentManager manager,
            ServiceDB serviceDB,
            DatabaseMain db
    ) {
        this.manager = manager;
        this.serviceDB = serviceDB;
        this.db = db;
    }

    public ContentElement createPost(String date, String time, String name, String about, String text, String script, String viewMedia, String url, boolean archive, boolean approved
    ) {
        requireText(date, "Не выбрана дата.");
        requireText(time, "Не выбрано время.");
        requireText(name, "Введите название поста.");
        requireText(about, "Введите описание поста.");
        requireText(text, "Введите текст поста.");
        requireText(viewMedia, "Выберите вид медиа.");

        ContentElement post;

        if ("Ничего".equals(viewMedia)) {
            TextPost textPost = new TextPost();

            fillCommonFields(textPost, date, time, name, about, text, archive, approved
            );

            post = textPost;
        } else if ("Фото".equals(viewMedia) || "Видео".equals(viewMedia)) {

            requireText(
                    url,
                    "Для медиапоста необходимо выбрать файл."
            );

            if ("Видео".equals(viewMedia)) {
                requireText(
                        script,
                        "Для видео необходимо ввести сценарий."
                );
            }

            MediaPost mediaPost = new MediaPost();

            fillCommonFields(mediaPost, date, time, name, about, text, archive, approved
            );

            // Сначала устанавливаем вид медиа, затем сценарий.
            mediaPost.setViewMedia(viewMedia);
            mediaPost.setScript(script);
            mediaPost.setURL(url);

            post = mediaPost;
        } else {
            throw new IllegalArgumentException(
                    "Неизвестный вид медиа: " + viewMedia
            );
        }

        serviceDB.add(post, db);


        if (post.getIdDB() == null) {
            throw new IllegalStateException(
                    "Пост не был сохранён в базе данных."
            );
        }

        manager.add(post);
        Log.logInfo(
                "Создан пост. ID=" + post.getIdDB()
                        + ", название=\"" + post.getName() + "\""
                        + ", тип=" + post.getClass().getSimpleName()
        );
        return post;
    }

    private void fillCommonFields(
            ContentElement post,
            String date,
            String time,
            String name,
            String about,
            String text,
            boolean archive,
            boolean approved
    ) {
        post.setDate(date);
        post.setTime(time);
        post.setName(name);
        post.setAbout(about);
        post.setText(text);

        post.setApproved(approved);

        // В текущей модели published используется
        // как признак нахождения поста в архиве.
        post.setPublished(archive);
    }

    private static void requireText(
            String value,
            String errorMessage
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public ContentElement updatePost(
            ContentElement post,
            String date,
            String time,
            String name,
            String about,
            String text,
            String script,
            String viewMedia,
            String url,
            boolean archive,
            boolean approved
    ) {
        if (post == null) {
            throw new IllegalArgumentException(
                    "Пост для редактирования не выбран."
            );
        }

        requireText(date, "Не выбрана дата.");
        requireText(time, "Не выбрано время.");
        requireText(name, "Введите название поста.");
        requireText(about, "Введите описание поста.");
        requireText(text, "Введите текст поста.");
        requireText(viewMedia, "Выберите вид медиа.");

        if (post instanceof TextPost
                && !"Ничего".equals(viewMedia)) {
            throw new IllegalArgumentException(
                    "Нельзя изменить текстовый пост на медиапост."
            );
        }

        if (post instanceof MediaPost
                && "Ничего".equals(viewMedia)) {
            throw new IllegalArgumentException(
                    "Нельзя изменить медиапост на текстовый пост."
            );
        }

        if (post instanceof MediaPost) {
            requireText(
                    url,
                    "Для медиапоста необходимо выбрать файл."
            );

            if ("Видео".equals(viewMedia)) {
                requireText(
                        script,
                        "Для видео необходимо ввести сценарий."
                );
            }
        }

        fillCommonFields(
                post,
                date,
                time,
                name,
                about,
                text,
                archive,
                approved
        );

        if (post instanceof MediaPost mediaPost) {
            mediaPost.setViewMedia(viewMedia);
            mediaPost.setScript(script);
            mediaPost.setURL(url);
        }

        manager.update(post, serviceDB);

        return post;
    }
}