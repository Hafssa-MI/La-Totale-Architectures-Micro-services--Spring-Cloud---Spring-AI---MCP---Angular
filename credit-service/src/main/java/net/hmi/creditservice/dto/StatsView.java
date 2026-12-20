package net.hmi.creditservice.dto;

/** avgDecisionDelaySeconds est null s'il n'y a aucune demande traitée sur la période. */
public record StatsView(long pending, long accepted, long refused, Double avgDecisionDelaySeconds) { }
