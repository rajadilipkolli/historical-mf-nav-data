package com.github.rajadilipkolli.dailynav.infrastructure.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.jdbc.core.JdbcTemplate;

class TextToSqlGeneratorTest {

  @Test
  void shouldRejectDataModifyingCTE() {
    ChatModel chatModel = mock(ChatModel.class);
    JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    String generatedSql =
        "WITH u AS (UPDATE schemes SET scheme_name = 'hacked' RETURNING *) SELECT * FROM u;";
    when(chatModel.getOptions()).thenReturn(ChatOptions.builder().build());
    when(chatModel.call(any(Prompt.class)))
        .thenReturn(new ChatResponse(List.of(new Generation(new AssistantMessage(generatedSql)))));

    TextToSqlGenerator generator =
        new TextToSqlGenerator(ChatClient.builder(chatModel).build(), jdbcTemplate);

    assertThat(generator.execute("Find mutual fund schemes"))
        .contains("unable to generate a valid SQL query");
    verify(chatModel, atLeastOnce()).call(any(Prompt.class));
    verifyNoInteractions(jdbcTemplate);
  }
}
