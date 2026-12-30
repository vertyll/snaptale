package com.vertyll.snaptale.follow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import com.vertyll.snaptale.IntegrationTest;
import com.vertyll.snaptale.TestUsers;
import com.vertyll.snaptale.TestUsers.TestUser;
import com.vertyll.snaptale.common.ErrorCode;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static com.vertyll.snaptale.TestUsers.as;

@IntegrationTest
class SocialIT {

    @Autowired
    MockMvc mvc;

    @Autowired
    TestUsers users;

    @Test
    void followingShowsOnTheProfileAndInTheFollowingList() throws Exception {
        TestUser star = users.create("Gwiazda");
        TestUser fan = users.create("Fan");

        mvc.perform(put("/me/following/%d".formatted(star.id())).with(as(fan)).with(csrf()))
            .andExpect(status().isNoContent());
        mvc.perform(put("/me/following/%d".formatted(star.id())).with(as(fan)).with(csrf()))
            .andExpect(status().isNoContent());

        mvc.perform(get("/users/" + star.id()).with(as(fan)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.user.name").value("Gwiazda"))
            .andExpect(jsonPath("$.follows.followers").value(1))
            .andExpect(jsonPath("$.followed_by_me").value(true))
            .andExpect(jsonPath("$.likes").value(0));
        mvc.perform(get("/users/" + star.id())).andExpect(jsonPath("$.followed_by_me").value(false));
        mvc.perform(get("/me/following").with(as(fan)))
            .andExpect(jsonPath("$.items[0].id").value(String.valueOf(star.id())));

        mvc.perform(delete("/me/following/%d".formatted(star.id())).with(as(fan)).with(csrf()))
            .andExpect(status().isNoContent());
        mvc.perform(get("/users/" + star.id())).andExpect(jsonPath("$.follows.followers").value(0));
    }

    @Test
    void nobodyFollowsThemselvesOrAMissingUser() throws Exception {
        TestUser user = users.create("Samotnik");

        mvc.perform(put("/me/following/%d".formatted(user.id())).with(as(user)).with(csrf()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value(ErrorCode.FOLLOW_SELF.key()));
        mvc.perform(put("/me/following/999999999").with(as(user)).with(csrf()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value(ErrorCode.USER_NOT_FOUND.key()));
    }

    @Test
    void suggestionsLeaveOutTheViewerAndThoseTheyFollow() throws Exception {
        TestUser viewer = users.create("Widz");
        TestUser followed = users.create("Obserwowany");
        users.create("Inny");
        mvc.perform(put("/me/following/%d".formatted(followed.id())).with(as(viewer)).with(csrf()))
            .andExpect(status().isNoContent());

        mvc.perform(get("/users/suggested").with(as(viewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[*].id", not(hasItem(String.valueOf(viewer.id())))))
            .andExpect(jsonPath("$.items[*].id", not(hasItem(String.valueOf(followed.id())))));
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "Żaneta Fala",
            "zaneta",
            "@żanetafala",
            " fala "
        }
    )
    void findsPeopleByANameOrAHandle(String query) throws Exception {
        TestUser person = users.create("Żaneta Fala");

        mvc.perform(get("/users").param("q", query))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[*].id", hasItem(String.valueOf(person.id()))))
            .andExpect(jsonPath("$.items[0].followed_by_me").value(false));
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "",
            "   ",
            "012345678901234567890123456789012345678901234567890"
        }
    )
    void refusesToFindPeopleByNothingOrByTooMuch(String query) throws Exception {
        mvc.perform(get("/users").param("q", query)).andExpect(status().isBadRequest());
    }

    @Test
    void showsWhomAPersonFollowsAndWhoFollowsThem() throws Exception {
        TestUser viewer = users.create("Widz");
        TestUser person = users.create("Osoba");
        mvc.perform(put("/me/following/" + person.id()).with(as(viewer)).with(csrf()))
            .andExpect(status().isNoContent());

        mvc.perform(get("/users/" + person.id() + "/followers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items.length()").value(1))
            .andExpect(jsonPath("$.items[0].id").value(String.valueOf(viewer.id())))
            .andExpect(jsonPath("$.items[0].followed_by_me").value(false));
        mvc.perform(get("/users/" + viewer.id() + "/following").with(as(viewer)))
            .andExpect(jsonPath("$.items[0].id").value(String.valueOf(person.id())))
            .andExpect(jsonPath("$.items[0].followed_by_me").value(true))
            .andExpect(jsonPath("$.next").doesNotExist());
    }
}
