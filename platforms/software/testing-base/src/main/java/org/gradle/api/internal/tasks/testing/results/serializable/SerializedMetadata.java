/*
 * Copyright 2024 the original author or authors.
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

package org.gradle.api.internal.tasks.testing.results.serializable;

import java.util.Map;

/**
 * Represents the grouped metadata from a single test metadata event in a binary format that can be serialized to disk.
 */
public final class SerializedMetadata {
    private final long logTime;

    public SerializedMetadata(long logTime, Map<String, Object> metadata) {
        this.logTime = logTime;
    }

    public long getLogTime() {
        return logTime;
    }

}
