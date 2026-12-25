package com.vertyll.snaptale.translation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class IcuMessagesTest {

    @Test
    void asksForEveryPluralFormOfTheLanguageOrForOtherAlone() {
        assertThat(IcuMessages.requiredPluralForms("pl", "{count, plural, one {#} other {#}}"))
            .contains("one, few, many, other");
        assertThat(IcuMessages.requiredPluralForms("en", "{count, plural, one {#} fwe {#} other {#}}"))
            .contains("one, other");
        assertThat(IcuMessages.requiredPluralForms("pl", "{sex, select, other {{count, plural, one {#} other {#}}}}"))
            .contains("one, few, many, other");
        assertThat(IcuMessages.requiredPluralForms("en", "{place, selectordinal, one {#st} other {#th}}"))
            .contains("one, two, few, other");
        assertThat(IcuMessages.requiredPluralForms("pl", "{count, plural, =0 {none} other {(#)}}")).isEmpty();
        assertThat(IcuMessages.requiredPluralForms("pl", "{count, plural, one {#} few {#} many {#} other {#}}"))
            .isEmpty();
    }
}
