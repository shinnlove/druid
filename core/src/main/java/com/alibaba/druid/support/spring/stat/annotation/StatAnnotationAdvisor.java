/*
 * Copyright 1999-2018 Alibaba Group Holding Ltd.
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
package com.alibaba.druid.support.spring.stat.annotation;

import com.alibaba.druid.support.spring.stat.DruidStatInterceptor;
import org.aopalliance.aop.Advice;
import org.springframework.aop.Pointcut;
import org.springframework.aop.support.AbstractPointcutAdvisor;
import org.springframework.aop.support.ComposablePointcut;
import org.springframework.aop.support.annotation.AnnotationMatchingPointcut;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;

@SuppressWarnings("serial")
public class StatAnnotationAdvisor extends AbstractPointcutAdvisor implements BeanFactoryAware {
    private Advice advice;
    private Pointcut pointcut;
    private DruidStatInterceptor druidStatInterceptor;

    /** 初始化 StatAnnotationAdvisor，保存 druidStatInterceptor。 */
    public StatAnnotationAdvisor(DruidStatInterceptor druidStatInterceptor) {
        this.druidStatInterceptor = druidStatInterceptor;
        this.advice = buildAdvice();
        this.pointcut = buildPointcut();
    }

    /** 读取保存在 this.pointcut 的 Pointcut 值。 */
    public Pointcut getPointcut() {
        return this.pointcut;
    }

    /** 读取保存在 this.advice 的 Advice 值。 */
    public Advice getAdvice() {
        return this.advice;
    }

    /** 根据运行时类型分别处理 BeanFactoryAware，对应分支可在此方法中定位。 */
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        if (this.advice instanceof BeanFactoryAware) {
            ((BeanFactoryAware) this.advice).setBeanFactory(beanFactory);
        }
    }

    /** 本方法向 StatAnnotationAdvisor 等本类调用点返回 Advice。 */
    protected Advice buildAdvice() {
        return druidStatInterceptor;
    }

    /** 构造 Pointcut 时会创建 AnnotationMatchingPointcut、ComposablePointcut。 */
    protected Pointcut buildPointcut() {
        Pointcut cpc = new AnnotationMatchingPointcut(Stat.class, true);
        Pointcut mpc = AnnotationMatchingPointcut.forMethodAnnotation(Stat.class);

        ComposablePointcut result = new ComposablePointcut(cpc).union(mpc);

        return result;
    }

}
