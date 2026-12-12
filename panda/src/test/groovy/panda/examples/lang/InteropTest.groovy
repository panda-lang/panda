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
import panda.interpreter.utils.PandaUtils
import panda.std.Option

import static org.junit.jupiter.api.Assertions.assertEquals

@CompileStatic
class InteropTest extends PandaTestSpecification {

    @Test
    void 'should compile and execute source' () {
        assertEquals(Option.of('panda-panda-lang-panda-lang-2-panda-3-foo-bar-true'), launch('/lang/', 'interop.panda'))
    }

    @Test
    void 'should prefer fixed parameters before expanding varargs' (@TempDir File directory) {
        File script = new File(directory, 'overload.panda')
        script.text = """import panda.examples.lang.Overloads

main {
    Overloads overloads = new Overloads()
    return overloads.pick('a') + '-' + overloads.pick('a', 'b')
}"""

        assertEquals(Option.of('fixed-expanded'), PandaUtils.load(directory, script).get().launch().get())
    }

}

class FixedOverload {

    String pick(String value) {
        return 'fixed'
    }

}

class Overloads extends FixedOverload {

    String pick(String... values) {
        return 'expanded'
    }

}
