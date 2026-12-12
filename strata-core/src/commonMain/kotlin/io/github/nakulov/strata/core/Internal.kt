package io.github.nakulov.strata.core

/**
 * Маркер внутреннего действия: его порождает только Processor через [Reaction.Next], снаружи его не отправить.
 */
public interface Internal : Action
