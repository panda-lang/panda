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

package panda.interpreter.architecture.type.member;

import panda.interpreter.architecture.type.Type;
import panda.interpreter.architecture.type.Typed;
import panda.interpreter.architecture.type.member.parameter.PropertyParameter;
import panda.interpreter.architecture.type.signature.Signature;
import panda.interpreter.runtime.ProcessStack;
import panda.std.Option;

import java.util.List;
import java.util.stream.Collectors;

public abstract class AbstractParametrizedMember<E extends Member> extends AbstractMember<E> implements ParametrizedMember {

    private final List<? extends PropertyParameter> parameters;
    private final MemberInvoker<E, Object, Object> invoker;
    private final Option<Signature> varArgsComponent;

    protected AbstractParametrizedMember(PandaParametrizedExecutableBuilder<E, ?> builder) {
        super(builder);

        this.parameters = builder.parameters;
        this.invoker = builder.invoker;
        this.varArgsComponent = Option.of(builder.varArgsComponent);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object invoke(ProcessStack stack, Object instance, Object... arguments) throws Exception {
        return invoker.invoke((E) this, stack, instance, arguments);
    }

    @Override
    public boolean isInvokableBy(List<? extends Typed> arguments) {
        int required = parameters.size() - (varArgsComponent.isDefined() ? 1 : 0);

        if (arguments.size() < required || (varArgsComponent.isEmpty() && arguments.size() != required)) {
            return false;
        }

        int count = acceptsVarArgsArray(arguments) ? required : arguments.size();

        for (int index = 0; index < count; index++) {
            Type parameter = index < required ? parameters.get(index).getKnownType() : varArgsComponent.get().toType();

            if (!parameter.isAssignableFrom(arguments.get(index).toType())) {
                return false;
            }
        }

        return true;
    }

    @Override
    public List<Signature> getParameterSignatures() {
        return getParameters().stream()
                .map(PropertyParameter::getSignature)
                .collect(Collectors.toList());
    }

    @Override
    public List<? extends PropertyParameter> getParameters() {
        return parameters;
    }

    @Override
    public Option<Signature> getVarArgsComponent() {
        return varArgsComponent;
    }

}
