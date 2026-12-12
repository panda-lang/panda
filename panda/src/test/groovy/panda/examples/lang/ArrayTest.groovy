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

package panda.examples.lang

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import panda.examples.PandaTestSpecification
import panda.interpreter.parser.PandaParserFailure
import panda.interpreter.utils.PandaUtils
import panda.std.Option

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertTrue

@CompileStatic
class ArrayTest extends PandaTestSpecification {

    @Test
    void 'should compile and execute' () {
        assertEquals(Option.of('a' as char), launch('/lang/', 'array.panda'))
    }

    @Test
    void 'should retain the component type and expose Option methods' (@TempDir File directory) {
        File script = new File(directory, 'array.panda')
        script.text = """import panda.std.Option

main {
    Array<Pair<String, Int>> pairs = new Array<Pair<String, Int>>(1)
    Array<String> values = new Array<String>(pairs.size())
    if (Option.none().isEmpty() && values.get(0).isEmpty()) {
        values.set(0, 'panda')
    }

    return values.getJavaArray()
}"""

        Object result = PandaUtils.load(directory, script).get().launch().get().get()
        assertEquals(String[].class, result.class)
        assertEquals(['panda'], ((String[]) result).toList())
    }

    @Test
    void 'should apply numeric conversions before storing elements' (@TempDir File directory) {
        File script = new File(directory, 'array.panda')
        script.text = """main {
    Array<Double> values = new Array<Double>(1)
    values.set(0, 42)
    return values.get(0).get()
}"""

        assertEquals(Option.of(42.0d), PandaUtils.load(directory, script).get().launch().get())
    }

    @Test
    void 'should reject incompatible array elements and malformed signatures' (@TempDir File directory) {
        File script = new File(directory, 'array.panda')

        for (String source : [
                'Array<String> values = new Array<String>(1)\n    values.set(0, 42)',
                'Array<Pair<String, Int>> values = new Array<Pair<Int, String>>(1)',
                'Array<Int>> values = new Array<Int>(1)',
                'Array<Int, String> values = new Array<Int, String>(1)'
        ]) {
            script.text = "main {\n    " + source + "\n}"
            assertTrue(PandaUtils.load(directory, script).getError() instanceof PandaParserFailure, source)
        }
    }

}
