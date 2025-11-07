/*
 * Copyright 2021 the original author or authors.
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

package org.gradle.smoketests

import org.gradle.integtests.fixtures.configurationcache.ConfigurationCacheProblemsFixture

class GradleBuildIsolatedProjectsSmokeTest extends AbstractGradleBuildIsolatedProjectsSmokeTest {

    def "can run Gradle build tasks with isolated projects enabled"() {
        def fixture = new ConfigurationCacheProblemsFixture(testProjectDir)
        given:
        def tasks = [
            "build",
            "sanityCheck",
            "test",
            "embeddedIntegTest",
            // AsciidoctorTask only became CC compatible in version 5 (https://github.com/asciidoctor/asciidoctor-gradle-plugin/issues/564),
            // skip these tasks to avoid non-IP problems
            "-x", ":docs:samplesMultiPage",
            "-x", ":docs:userguideMultiPage",
            "-x", ":docs:userguideSinglePageHtml"
        ]

        when:
        maxIsolatedProjectProblems = 2
        isolatedProjectsRun(tasks)

        then:
        result.assertConfigurationCacheStateStoreDiscarded()

        fixture.assertHtmlReportHasProblems(result.output) {
            totalProblemsCount = 2
            withUniqueProblems(
                "Project :kotlin-dsl cannot dynamically look up a property in the parent project :",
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

                "Project :docs cannot dynamically look up a property in the parent project :",
            )
        }
    }
}
