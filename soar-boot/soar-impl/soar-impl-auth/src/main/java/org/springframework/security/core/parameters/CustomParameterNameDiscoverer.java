package org.springframework.security.core.parameters;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.parameters.AnnotationParameterNameDiscoverer;
import org.springframework.web.bind.annotation.RequestParam;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

public class CustomParameterNameDiscoverer extends AnnotationParameterNameDiscoverer {
    private final static Pattern pattern = Pattern.compile("arg\\d+");
    public CustomParameterNameDiscoverer(String... annotationClassToUse) {
        this(new HashSet<>(Arrays.asList(annotationClassToUse)));
    }

    public CustomParameterNameDiscoverer(Set<String> annotationClassesToUse) {
        super(annotationClassesToUse);
    }

    @Override
    public String[] getParameterNames(Method method) {
        Parameter[] parameters = method.getParameters();
        String[] paramNames = new String[parameters.length];
        for(int i=0;i<parameters.length;i++){
            paramNames[i] = parameters[i].getName();
            if(pattern.matcher(paramNames[i]).matches()){
                Annotation[] annos = method.getParameterAnnotations()[i];
                if(annos!=null && annos.length>0){
                    for(Annotation annotation: annos){
                        if(RequestParam.class.isAssignableFrom(annotation.annotationType())){
                            String name = ((RequestParam)annotation).value();
                            if(StringUtils.isEmpty(paramNames[i])){
                                name = ((RequestParam)annotation).name();
                            }
                            if(!StringUtils.isEmpty(name)){
                                paramNames[i] = name;
                            }
                            break;
                        }
                    }
                }
            }
        }
        return paramNames;
    }
}
