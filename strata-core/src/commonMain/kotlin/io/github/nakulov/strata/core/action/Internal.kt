package io.github.nakulov.strata.core.action

/**
 * Маркер действия, которое фича отправляет себе сама: процессор возвращает его в
 * [io.github.nakulov.strata.core.processor.Reaction.Next]. Отправить его снаружи через `accept` нельзя, код не
 * скомпилируется.
 */
public interface Internal : Action
