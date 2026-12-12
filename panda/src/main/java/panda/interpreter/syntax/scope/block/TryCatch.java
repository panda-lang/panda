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

package panda.interpreter.syntax.scope.block;

import org.jetbrains.annotations.Nullable;
import panda.interpreter.architecture.dynamic.AbstractExecutableStatement;
import panda.interpreter.architecture.dynamic.ControlledExecutable;
import panda.interpreter.architecture.statement.Scope;
import panda.interpreter.architecture.statement.Variable;
import panda.interpreter.source.Location;
import panda.interpreter.runtime.ProcessStack;
import panda.interpreter.runtime.Result;

import java.util.HashMap;
import java.util.Map;

public final class TryCatch extends AbstractExecutableStatement implements ControlledExecutable {

    private final Scope tryBlock;
    private final Scope finallyBlock;
    private final Map<Class<? extends Throwable>, Data> catchContainers = new HashMap<>();

    public TryCatch(Location location, Scope tryBlock, Scope finallyBlock) {
        super(location);
        this.tryBlock = tryBlock;
        this.finallyBlock = finallyBlock;
    }

    @Override
    public @Nullable Object execute(ProcessStack stack, Object instance) throws Exception {
        return controlledCall(stack, instance);
    }

    @Override
    public @Nullable Result<?> controlledCall(ProcessStack stack, Object instance) throws Exception {
        Result<?> result;

        try {
            result = stack.callScope(instance, tryBlock);
        } catch (Throwable throwable) {
            Data catchData = catchContainers.get(throwable.getClass());

            if (catchData == null) {
                catchData = catchContainers.entrySet().stream()
                        .filter(entry -> entry.getKey().isAssignableFrom(throwable.getClass()))
                        .findFirst()
                        .map(Map.Entry::getValue)
                        .orElse(null);
            }

            if (catchData == null) {
                throw throwable;
            }

            stack.getCurrentFrame().set(catchData.variable.getPointer(), throwable);
            result = stack.callScope(instance, catchData.block);
        } finally {
            Result<?> finallyResult = stack.callScope(instance, finallyBlock);

            if (finallyResult != null) {
                return finallyResult;
            }
        }

        return result;
    }

    public TryCatch addHandler(Class<? extends Throwable> type, Variable variable, Scope block) {
        catchContainers.put(type, new Data(variable, block));
        return this;
    }

    private static final class Data {

        private final Variable variable;
        private final Scope block;

        public Data(Variable variable, Scope block) {
            this.variable = variable;
            this.block = block;
        }

    }

}
