# Design

## Context

The project compiles tests for Java 17 and production classes for Java 11.

## Goals / Non-Goals

Refresh explicit pins while preserving lifecycle bindings and publication settings.

## Decisions

Use stable numeric releases to avoid preview tooling. Keep exact versions in the POM so builds do not follow a moving version range.

## Risks / Trade-offs

Plugin defaults can change. Check test discovery, class versions and a separate module consumer. Exercise documentation plugins separately from verify.
