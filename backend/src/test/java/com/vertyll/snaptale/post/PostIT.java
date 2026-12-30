package com.vertyll.snaptale.post;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import com.vertyll.snaptale.IntegrationTest;
import com.vertyll.snaptale.TestMedia;
import com.vertyll.snaptale.TestUsers;
import com.vertyll.snaptale.TestUsers.TestUser;
import com.vertyll.snaptale.common.ErrorCode;
import com.vertyll.snaptale.common.MessageKeys;
import com.vertyll.snaptale.common.ValidationLimits;

import com.jayway.jsonpath.JsonPath;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static com.vertyll.snaptale.TestUsers.as;

@IntegrationTest
class PostIT {

    private static final String PUBLIC_URL = "http://localhost:4200/api";

    @Autowired
    MockMvc mvc;

    @Autowired
    TestUsers users;

    @Value("${application.media.directory}")
    Path mediaDirectory;

    @Test
    void newPostAppearsInTheFeedWithItsVideoServedFromMedia() throws Exception {
        TestUser author = users.create("Autor");
        long postId = createPost(author, "Pierwszy film");

        String videoUrl = JsonPath.read(content(get("/posts/" + postId)), "$.post.video_url");
        assertThat(videoUrl).startsWith("/media/videos/").endsWith(".mp4");
        mvc.perform(get(videoUrl)).andExpect(status().isOk());
        mvc.perform(get("/posts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[?(@.id == '%d')].author.name".formatted(postId)).value("Autor"))
            .andExpect(jsonPath("$.items").isArray());
    }

    @Test
    void likesAndCommentsAreCountedPerViewer() throws Exception {
        TestUser author = users.create("Autor");
        TestUser fan = users.create("Fan");
        long postId = createPost(author, "Do polubienia");

        mvc.perform(put("/me/likes/%d".formatted(postId)).with(as(fan)).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(put("/me/likes/%d".formatted(postId)).with(as(fan)).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(
            post("/posts/%d/comments".formatted(postId)).with(as(fan))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"text\":\"Świetne!\"}")
        )
            .andExpect(status().isCreated())
            .andExpect(header().string(HttpHeaders.LOCATION, matchesPattern("http.*/api/posts/\\d+/comments/\\d+")))
            .andExpect(jsonPath("$.author.name").value("Fan"));

        mvc.perform(get("/posts/" + postId).with(as(fan)))
            .andExpect(jsonPath("$.post.like_count").value(1))
            .andExpect(jsonPath("$.post.liked_by_me").value(true))
            .andExpect(jsonPath("$.post.comment_count").value(1))
            .andExpect(jsonPath("$.newer").isEmpty())
            .andExpect(jsonPath("$.older").isEmpty());
        mvc.perform(get("/posts/" + postId)).andExpect(jsonPath("$.post.liked_by_me").value(false));
        mvc.perform(get("/posts/%d/comments".formatted(postId)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].text").value("Świetne!"))
            .andExpect(jsonPath("$.items[0].author.name").value("Fan"));
        mvc.perform(get("/me/likes").with(as(fan)))
            .andExpect(jsonPath("$.items.length()").value(1))
            .andExpect(jsonPath("$.items[0].id").value(String.valueOf(postId)));

        mvc.perform(delete("/me/likes/%d".formatted(postId)).with(as(fan)).with(csrf()))
            .andExpect(status().isNoContent());
        mvc.perform(get("/posts/" + postId)).andExpect(jsonPath("$.post.like_count").value(0));
    }

    @Test
    void likedPostsComeFromTheOneLikedLast() throws Exception {
        TestUser author = users.create("Autor");
        TestUser fan = users.create("Fan");
        long older = createPost(author, "Starszy");
        long newer = createPost(author, "Nowszy");
        for (long postId : new long[] {
            newer,
            older
        }) {
            mvc.perform(put("/me/likes/%d".formatted(postId)).with(as(fan)).with(csrf()))
                .andExpect(status().isNoContent());
        }

        mvc.perform(get("/me/likes").with(as(fan)))
            .andExpect(jsonPath("$.items[0].id").value(String.valueOf(older)))
            .andExpect(jsonPath("$.items[1].id").value(String.valueOf(newer)))
            .andExpect(jsonPath("$.next").doesNotExist());
        mvc.perform(get("/me/likes")).andExpect(status().isUnauthorized());
    }

    @Test
    void theFollowedFeedHoldsOnlyThePostsOfPeopleFollowed() throws Exception {
        TestUser star = users.create("Gwiazda");
        TestUser stranger = users.create("Obcy");
        TestUser fan = users.create("Fan");
        long followed = createPost(star, "Od gwiazdy");
        createPost(stranger, "Od obcego");

        mvc.perform(get("/me/feed").with(as(fan))).andExpect(jsonPath("$.items").isEmpty());
        mvc.perform(put("/me/following/%d".formatted(star.id())).with(as(fan)).with(csrf()))
            .andExpect(status().isNoContent());

        mvc.perform(get("/me/feed").with(as(fan)))
            .andExpect(jsonPath("$.items.length()").value(1))
            .andExpect(jsonPath("$.items[0].id").value(String.valueOf(followed)));
        mvc.perform(get("/me/feed")).andExpect(status().isUnauthorized());
    }

    @Test
    void aListGoesOnWhereItEndedAlthoughANewerPostCame() throws Exception {
        TestUser author = users.create("Autor");
        List<Long> newestFirst = new ArrayList<>();
        for (int i = 0; i <= PostCatalog.PAGE_SIZE; i++) {
            newestFirst.addFirst(createPost(author, "Film " + i));
        }
        String address = "/users/%d/posts".formatted(author.id());

        String first = content(get(address));
        createPost(author, "Nowszy");
        String next = JsonPath.read(first, "$.next");
        String second = content(get(URI.create(next.substring(PUBLIC_URL.length()))));

        assertThat(next).startsWith(PUBLIC_URL + address + "?cursor=");
        assertThat(ids(first)).isEqualTo(newestFirst.subList(0, PostCatalog.PAGE_SIZE));
        assertThat(ids(second)).containsExactly(newestFirst.getLast());
        assertThat(second).doesNotContain("\"next\"");
        mvc.perform(get(address).param("cursor", "nonsense")).andExpect(status().isBadRequest());
        mvc.perform(get("/posts").queryParam("cursor", next.substring(next.indexOf('=') + 1)))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/posts/first")).andExpect(status().isNotFound());

        mvc.perform(get(address).queryParam("limit", "2"))
            .andExpect(jsonPath("$.items.length()").value(2))
            .andExpect(jsonPath("$.next").value(startsWith(PUBLIC_URL + address + "?limit=2&cursor=")));
        mvc.perform(get(address).param("limit", "0")).andExpect(status().isBadRequest());
        mvc.perform(get(address).param("limit", String.valueOf(ValidationLimits.PAGE_MAX_SIZE + 1)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void aPostNamesItsNeighborsAmongThoseOfItsAuthor() throws Exception {
        TestUser author = users.create("Autor");
        long older = createPost(author, "Starszy");
        long middle = createPost(author, "Środkowy");
        long newer = createPost(author, "Nowszy");
        createPost(users.create("Obcy"), "Cudzy");

        mvc.perform(get("/posts/" + middle))
            .andExpect(jsonPath("$.newer.id").value(String.valueOf(newer)))
            .andExpect(jsonPath("$.older.id").value(String.valueOf(older)));
    }

    @Test
    void findsPostsByTheirTextAndTakesAWildcardAsItIs() throws Exception {
        createPost(users.create("Autor"), "Zachód słońca w 100%");

        mvc.perform(get("/posts").param("q", "zachód"))
            .andExpect(jsonPath("$.items[0].text").value("Zachód słońca w 100%"));
        mvc.perform(get("/posts").param("q", "100%")).andExpect(jsonPath("$.items.length()").value(1));
        mvc.perform(get("/posts").param("q", "s%w")).andExpect(jsonPath("$.items").isEmpty());
        mvc.perform(get("/posts").param("q", "x".repeat(51))).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "{}",
            "{\"text\": null}"
        }
    )
    void aRequiredFieldLeftOutOrNullIsNamed(String body) throws Exception {
        TestUser author = users.create("Autor");
        long postId = createPost(author, "Post");

        mvc.perform(
            post("/posts/%d/comments".formatted(postId)).with(as(author))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
        ).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.text.code").value(MessageKeys.REQUIRED));
    }

    @Test
    void commentsOfAMissingPostAreNotFound() throws Exception {
        mvc.perform(get("/posts/999999999/comments"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value(ErrorCode.POST_NOT_FOUND.key()));
    }

    @Test
    void onlyTheAuthorDeletesAPostAndItsVideoGoesWithIt() throws Exception {
        TestUser author = users.create("Autor");
        TestUser stranger = users.create("Obcy");
        long postId = createPost(author, "Do usunięcia");
        String videoUrl = JsonPath.read(content(get("/posts/" + postId)), "$.post.video_url");
        Path video = mediaDirectory.resolve(videoUrl.substring("/media/".length()));
        assertThat(video).exists();

        mvc.perform(delete("/posts/" + postId).with(as(stranger)).with(csrf()))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value(ErrorCode.POST_NOT_OWNER.key()));
        mvc.perform(delete("/posts/" + postId).with(as(author)).with(csrf())).andExpect(status().isNoContent());

        mvc.perform(get("/posts/" + postId))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value(ErrorCode.POST_NOT_FOUND.key()));
        assertThat(Files.exists(video)).isFalse();
    }

    @Test
    void commentsAreRemovedByTheirAuthorOrThePostAuthorOnly() throws Exception {
        TestUser author = users.create("Autor");
        TestUser commenter = users.create("Komentujący");
        TestUser stranger = users.create("Obcy");
        long postId = createPost(author, "Post");
        long first = comment(postId, commenter);
        long second = comment(postId, commenter);

        mvc.perform(delete("/posts/%d/comments/%d".formatted(postId, first)).with(as(stranger)).with(csrf()))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value(ErrorCode.COMMENT_NOT_OWNER.key()));
        mvc.perform(delete("/posts/%d/comments/%d".formatted(postId, first)).with(as(commenter)).with(csrf()))
            .andExpect(status().isNoContent());
        mvc.perform(delete("/posts/%d/comments/%d".formatted(postId, second)).with(as(author)).with(csrf()))
            .andExpect(status().isNoContent());
    }

    @Test
    void uploadRejectsAMissingTextOrSomethingThatIsNotAnMp4() throws Exception {
        TestUser author = users.create("Autor");

        mvc.perform(
            multipart("/posts").file(TestMedia.notAVideo("video")).param("text", "Opis").with(as(author)).with(csrf())
        )
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value(ErrorCode.MEDIA_VIDEO_UNSUPPORTED.key()));
        mvc.perform(multipart("/posts").param("text", "Opis").with(as(author)).with(csrf()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value(ErrorCode.MEDIA_VIDEO_REQUIRED.key()));
        mvc.perform(multipart("/posts").file(TestMedia.video("video")).param("text", " ").with(as(author)).with(csrf()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.text.code").value(MessageKeys.REQUIRED));
    }

    private long createPost(TestUser author, String text) {
        return id(
            created(
                multipart("/posts").file(TestMedia.video("video")).param("text", text).with(as(author)).with(csrf())
            )
        );
    }

    private long comment(long postId, TestUser author) {
        return id(
            created(
                post("/posts/%d/comments".formatted(postId)).with(as(author))
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"text\":\"Komentarz\"}")
            )
        );
    }

    private String created(RequestBuilder request) {
        MvcTestResult result = MockMvcTester.create(mvc).perform(request);
        assertThat(result).hasStatus(HttpStatus.CREATED);
        return new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
    }

    private String content(RequestBuilder request) {
        MvcTestResult result = MockMvcTester.create(mvc).perform(request);
        assertThat(result).hasStatusOk();
        return new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
    }

    private static List<Long> ids(String json) {
        return JsonPath.<List<String>>read(json, "$.items[*].id").stream().map(Long::valueOf).toList();
    }

    private static long id(String json) {
        return Long.parseLong(JsonPath.read(json, "$.id"));
    }
}
