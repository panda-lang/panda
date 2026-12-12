/*
 * Copyright (c) 2021 dzikoysk
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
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

package panda.shell

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import panda.interpreter.logging.SystemLogger
import panda.interpreter.runtime.PandaProcessFailure

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertThrows

@CompileStatic
final class PandaShellTest {

    private static final PandaShell SHELL = new PandaShell(() -> new SystemLogger(), System.in)

    @Test
    void 'should run package' () throws Exception {
        SHELL.invoke("--level=info", "../examples/summary-example/panda.cdn")
    }

    @Test
    void 'should run single script' () throws Exception {
        SHELL.invoke("--level=info", "../examples/hello_world.panda")
    }

    @Test
    void 'should report missing scripts' (@TempDir File directory) {
        assertThrows(FileNotFoundException.class, {
            SHELL.invoke(new File(directory, 'missing.panda').path)
        })
    }

    @Test
    void 'should preserve the source of an uncaught script failure' (@TempDir File directory) {
        File script = new File(directory, 'failure.panda')
        script.text = """main {
    try { log 'a'.charAt(2) } catch (Exception exception) { }
    if (true) {
        log 'b'.charAt(3)
    }
}"""

        RuntimeException failure = assertThrows(RuntimeException.class, {
            SHELL.invoke("--level=fatal", script.path)
        })
        PandaProcessFailure cause = (PandaProcessFailure) failure.cause
        assertEquals(StringIndexOutOfBoundsException.class, cause.exception.class)
        assertEquals([4, 3], cause.statements.collect { it.sourceLocation.displayLine })
        assertEquals(0, cause.stack.livingFramesOnStack.length)
    }

}
