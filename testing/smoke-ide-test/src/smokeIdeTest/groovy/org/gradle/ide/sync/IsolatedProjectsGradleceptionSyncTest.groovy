/*
 * Copyright 2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.gradle.ide.sync

import org.gradle.ide.starter.IdeScenarioBuilder
import org.gradle.integtests.fixtures.AvailableJavaHomes
import org.gradle.test.fixtures.file.DoesNotSupportNonAsciiPaths
import org.gradle.test.fixtures.file.TestFile

@DoesNotSupportNonAsciiPaths(reason = "This fixes weird compilation error during sync when running locally on MacOs. See https://github.com/gradle/gradle/issues/35525")
class IsolatedProjectsGradleceptionSyncTest extends AbstractIdeSyncTest {

    def setup() {
        ideXmxMb = 4096
    }

    def "can sync gradle/gradle build without problems"() {
        given:
        gradle()

        when:
        ideaSync(IDEA_COMMUNITY_VERSION)

        then:
        report.assertHtmlReportHasProblems {
            totalProblemsCount = 1
            withUniqueProblems(
                    "Project :kotlin-dsl cannot dynamically look up a property in the parent project :"
            )
            /*
            TODO This is coming from the Shadow plugin, we should submit an issue to them:
            Exception at `com.github.jengelman.gradle.plugins.shadow.internal.GradleCompatKt.findOptionalProperty(GradleCompat.kt:43)`
                org.gradle.api.InvalidUserCodeException: Project ':kotlin-dsl' cannot dynamically look up a property in the parent project ':'
                    at org.gradle.api.internal.project.DefaultProject.findProperty(DefaultProject.java:1157)
                    at com.github.jengelman.gradle.plugins.shadow.internal.GradleCompatKt.findOptionalProperty(GradleCompat.kt:43)
                    at com.github.jengelman.gradle.plugins.shadow.ShadowPlugin.configureBuildScan(ShadowPlugin.kt:44)
                    at com.github.jengelman.gradle.plugins.shadow.ShadowPlugin.apply(ShadowPlugin.kt:33)
                    at com.github.jengelman.gradle.plugins.shadow.ShadowPlugin.apply(ShadowPlugin.kt:12)
                    at org.gradle.kotlin.dsl.execution.Interpreter$ProgramHost.applyPluginsTo(Interpreter.kt:387)
                    at Program.execute(Unknown Source)
                    at java.base/java.lang.Thread.run(Thread.java:840)
            */
        }
    }

    def "can sync gradle/gradle incrementally without error"() {
        given:
        gradle()

        expect:
        ideaSync(
            IDEA_COMMUNITY_VERSION,
            IdeScenarioBuilder
                .initialImportProject()
                .appendTextToFile("subprojects/core-api/build.gradle.kts", "dependencies {}")
                .importProject()
                .finish()
        )
    }

    private void gradle() {
        new TestFile("build/gradleSources").copyTo(projectDirectory)
        projectFile("gradle.properties") << """
            org.gradle.configuration-cache.problems=warn
            org.gradle.unsafe.isolated-projects=true

            # gradle/gradle build contains gradle/gradle-daemon-jvm.properties, which requires daemon to be run with Java 17.
            # However, on CI JDK's installed not in the default location, and Gradle can't find appropriate toolchain to run.
            # So we need to specify required JDK explicitly.
            org.gradle.java.installations.paths=$AvailableJavaHomes.jdk17.javaHome.absolutePath

            # we don't want to publish scans
            systemProp.scan.dump=true
        """
    }
}
