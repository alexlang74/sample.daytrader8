FROM ubuntu:24.04

# DayTrader8 targets Java 8 / Jakarta EE 8 and builds with older Maven plugins
# (maven-war-plugin 2.2, etc.) that break under the strong encapsulation of
# JDK 16+. JDK 11 is the LTS sweet spot: it builds the project, runs the old
# plugins, and runs the Open Liberty runtime. Maven, git, and curl are stable
# system dependencies, so they belong in the image rather than the install step.
RUN apt-get update \
    && DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends \
        openjdk-11-jdk \
        maven \
        git \
        curl \
        ca-certificates \
    && rm -rf /var/lib/apt/lists/*

ENV JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64
ENV PATH="${JAVA_HOME}/bin:${PATH}"

USER ubuntu
