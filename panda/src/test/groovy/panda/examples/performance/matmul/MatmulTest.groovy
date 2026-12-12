/*
 * Copyright (c) 2021 dzikoysk
 *
 * Licensed under the Apache License, Version 2.0 (the "License")
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package panda.examples.performance.matmul

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import panda.examples.PandaTestSpecification
import panda.std.Option

import static org.junit.jupiter.api.Assertions.assertEquals

@CompileStatic
final class MatmulTest extends PandaTestSpecification {

    @Test
    void 'should multiply matrices' () {
        Option<Object> result = (Option<Object>) launch('/performance/', 'matmul.panda')

        assertEquals(-9.3358333d, ((Number) result.get()).doubleValue(), 0.0000001d)
    }

}
