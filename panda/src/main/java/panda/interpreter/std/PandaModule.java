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

package panda.interpreter.std;

import panda.interpreter.architecture.module.Module;
import panda.interpreter.architecture.module.TypeLoader;
import panda.interpreter.architecture.packages.Package;
import panda.interpreter.architecture.type.Type;
import panda.interpreter.architecture.type.generator.TypeGenerator;
import panda.interpreter.architecture.type.member.constructor.PandaConstructor;
import panda.interpreter.architecture.type.member.parameter.PropertyParameterImpl;
import panda.interpreter.architecture.type.signature.Signature;
import panda.interpreter.resource.Mappings;
import panda.interpreter.resource.Mappings.CustomInitializer;
import panda.interpreter.resource.mappings.java.JavaModule;
import panda.std.Array;
import panda.utilities.ClassUtils;

import java.util.Collections;

@Mappings(pkg = "panda", author = "panda", module = Package.DEFAULT_MODULE, commonPackage = "panda.std", classes = {
        "Option",
        "Pair",
        "Result"
})
public final class PandaModule implements CustomInitializer {

    @Override
    public void initialize(Module module, TypeGenerator typeGenerator, TypeLoader typeLoader) {
        Type array = JavaModule.generate(typeLoader, typeGenerator, module, Array.class);
        Signature size = typeLoader.forJavaType(int.class).get().getSignature();

        array.getConstructors().declare("Array", () -> PandaConstructor.builder()
                .type(array)
                .location(array.getLocation())
                .parameters(Collections.singletonList(new PropertyParameterImpl(0, size, "size")))
                .returnType(array.getSignature())
                .invoker((constructor, stack, instance, arguments) -> {
                    Signature[] generics = ((Signature) instance).getGenerics();
                    Class<?> component = generics.length == 0 ? Object.class : generics[0].toType().getAssociated().get();
                    return new Array<>((Object[]) java.lang.reflect.Array.newInstance(ClassUtils.getNonPrimitiveClass(component), (int) arguments[0]));
                })
                .build());

        typeLoader.load(array);
    }

}
