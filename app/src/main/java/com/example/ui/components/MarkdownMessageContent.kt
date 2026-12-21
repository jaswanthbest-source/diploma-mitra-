package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private sealed interface MdBlock {
  data class Code(val language: String, val content: String) : MdBlock
  data class Prose(val text: String) : MdBlock
}

private val CODE_BLOCK_CONTAINER = Color(0xFF0F172A)
private val CODE_HEADER_CONTAINER = Color(0xFF1E293B)
private val CODE_TEXT_COLOR = Color(0xFFE2E8F0)
private val CODE_MUTED_COLOR = Color(0xFF94A3B8)

@Composable
fun MarkdownMessageContent(
  text: String,
  textColor: Color,
  onCopyCode: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val blocks = remember(text) { splitMarkdownBlocks(text) }

  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
    blocks.forEach { block ->
      when (block) {
        is MdBlock.Code -> {
          CodeBlockCard(
            language = block.language,
            code = block.content,
            onCopyCode = { onCopyCode(block.content) },
          )
        }
        is MdBlock.Prose -> {
          ProseBlock(
            text = block.text,
            textColor = textColor,
            inlineCodeBg = MaterialTheme.colorScheme.surfaceVariant,
            inlineCodeColor = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}

@Composable
private fun CodeBlockCard(
  language: String,
  code: String,
  onCopyCode: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = CODE_BLOCK_CONTAINER,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(CODE_HEADER_CONTAINER)
            .padding(start = 12.dp, end = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = language.ifBlank { "code" }.lowercase(),
          style = MaterialTheme.typography.labelSmall,
          fontFamily = FontFamily.Monospace,
          color = CODE_MUTED_COLOR,
        )
        TextButton(onClick = onCopyCode) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = "Copy code",
            tint = CODE_TEXT_COLOR,
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Copy code",
            style = MaterialTheme.typography.labelSmall,
            color = CODE_TEXT_COLOR,
          )
        }
      }
      Text(
        text = code.trimEnd(),
        color = CODE_TEXT_COLOR,
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        modifier =
          Modifier.fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
      )
    }
  }
}

@Composable
private fun ProseBlock(
  text: String,
  textColor: Color,
  inlineCodeBg: Color,
  inlineCodeColor: Color,
) {
  val lines = remember(text) { text.trim('\n').lines() }
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    lines.forEach { rawLine ->
      val line = rawLine.trimEnd()
      when {
        line.isBlank() -> Spacer(modifier = Modifier.size(2.dp))
        line.startsWith("### ") -> {
          Text(
            text = formatInlineMarkdown(line.removePrefix("### "), inlineCodeBg, inlineCodeColor),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = textColor,
          )
        }
        line.startsWith("## ") -> {
          Text(
            text = formatInlineMarkdown(line.removePrefix("## "), inlineCodeBg, inlineCodeColor),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = textColor,
          )
        }
        line.startsWith("# ") -> {
          Text(
            text = formatInlineMarkdown(line.removePrefix("# "), inlineCodeBg, inlineCodeColor),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = textColor,
          )
        }
        line.trimStart().startsWith("- ") || line.trimStart().startsWith("* ") -> {
          val content = line.trimStart().drop(2)
          Row(verticalAlignment = Alignment.Top) {
            Text(
              text = "• ",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Bold,
              color = textColor,
            )
            Text(
              text = formatInlineMarkdown(content, inlineCodeBg, inlineCodeColor),
              style = MaterialTheme.typography.bodyMedium,
              color = textColor,
            )
          }
        }
        else -> {
          Text(
            text = formatInlineMarkdown(line, inlineCodeBg, inlineCodeColor),
            style = MaterialTheme.typography.bodyMedium,
            color = textColor,
          )
        }
      }
    }
  }
}

private fun splitMarkdownBlocks(raw: String): List<MdBlock> {
  val result = mutableListOf<MdBlock>()
  val lines = raw.lines()
  val proseBuffer = StringBuilder()
  var inCode = false
  var codeLang = ""
  val codeBuffer = StringBuilder()

  fun flushProse() {
    val text = proseBuffer.toString().trim('\n')
    if (text.isNotBlank()) result.add(MdBlock.Prose(text))
    proseBuffer.clear()
  }

  lines.forEach { line ->
    val trimmed = line.trimStart()
    if (trimmed.startsWith("```")) {
      if (!inCode) {
        flushProse()
        inCode = true
        codeLang = trimmed.removePrefix("```").trim()
        codeBuffer.clear()
      } else {
        result.add(MdBlock.Code(language = codeLang, content = codeBuffer.toString()))
        inCode = false
        codeLang = ""
        codeBuffer.clear()
      }
    } else if (inCode) {
      if (codeBuffer.isNotEmpty()) codeBuffer.append('\n')
      codeBuffer.append(line)
    } else {
      if (proseBuffer.isNotEmpty()) proseBuffer.append('\n')
      proseBuffer.append(line)
    }
  }

  if (inCode) {
    // Still streaming an unclosed code fence — show it cleanly as a code card!
    result.add(MdBlock.Code(language = codeLang, content = codeBuffer.toString()))
  } else {
    flushProse()
  }
  return result
}

private fun formatInlineMarkdown(
  input: String,
  codeBg: Color,
  codeColor: Color,
): AnnotatedString = buildAnnotatedString {
  var i = 0
  while (i < input.length) {
    when {
      input.startsWith("**", i) -> {
        val end = input.indexOf("**", i + 2)
        if (end != -1) {
          pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
          append(input.substring(i + 2, end))
          pop()
          i = end + 2
        } else {
          append("**")
          i += 2
        }
      }
      input[i] == '`' -> {
        val end = input.indexOf('`', i + 1)
        if (end != -1) {
          pushStyle(
            SpanStyle(
              fontFamily = FontFamily.Monospace,
              background = codeBg,
              color = codeColor,
              fontSize = 13.sp,
            )
          )
          append(input.substring(i + 1, end))
          pop()
          i = end + 1
        } else {
          append('`')
          i += 1
        }
      }
      else -> {
        append(input[i])
        i += 1
      }
    }
  }
}
