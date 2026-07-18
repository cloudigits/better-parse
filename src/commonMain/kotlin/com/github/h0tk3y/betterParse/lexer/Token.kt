package com.github.h0tk3y.betterParse.lexer

import com.github.h0tk3y.betterParse.parser.*

@OptionalExpectation
public expect annotation class Language(val value: String, val prefix: String, val suffix: String)

/**
 * Represents a basic detectable part of the input that may be [ignored] during parsing.
 * Parses to [TokenMatch].
 * The [name] only provides additional information.
 */
public abstract class Token(public var name: String? = null, public val ignored: Boolean) : Parser<TokenMatch> {

    // open (not abstract) so the expect class RegexToken below satisfies its own
    // contract in isolation, without needing to be declared abstract itself (which
    // would break commonMain's own regexToken() helpers that construct it directly).
    // Every real Token subclass, including every platform actual of RegexToken,
    // overrides this.
    public open fun match(input: CharSequence, fromIndex: Int): Int =
        error("${this::class.simpleName ?: "Token"} does not implement match()")

    override fun tryParse(tokens: TokenMatchesSequence, fromPosition: Int): ParseResult<TokenMatch> =
        tryParseImpl(tokens, fromPosition)

    private tailrec fun tryParseImpl(tokens: TokenMatchesSequence, fromPosition: Int): ParseResult<TokenMatch> {
        val tokenMatch = tokens[fromPosition] ?: return UnexpectedEof(this)
        return when {
            tokenMatch.type == this -> tokenMatch
            tokenMatch.type == noneMatched -> NoMatchingToken(tokenMatch)
            tokenMatch.type.ignored -> tryParseImpl(tokens, fromPosition + 1)
            else -> MismatchedToken(this, tokenMatch)
        }
    }
}

/** Token type indicating that there was no [Token] found to be matched by a [Tokenizer]. */
public val noneMatched: Token = object : Token("no token matched", false) {
    override fun match(input: CharSequence, fromIndex: Int): Int = 0
    override fun toString(): String = "noneMatched!"
}