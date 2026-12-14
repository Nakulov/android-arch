package io.github.nakulov.strata.core.action

/**
 * Маркер внутреннего действия: его порождает только Processor через
 * [io.github.nakulov.strata.core.processor.Reaction.Next], снаружи его не отправить.
 */
public interface Internal : Action
