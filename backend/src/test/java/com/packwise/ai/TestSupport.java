package com.packwise.ai;

import com.packwise.ai.rag.RagService;
import com.packwise.ai.skills.SkillRegistry;
import java.lang.reflect.Method;

/** Appelle les méthodes @PostConstruct "load()" sans démarrer Spring (tests unitaires purs). */
final class TestSupport {
    private TestSupport() {}

    static void load(Object component) throws Exception {
        Method m = component.getClass().getDeclaredMethod("load");
        m.setAccessible(true);
        m.invoke(component);
    }

    static ChecklistGenerator generator() throws Exception {
        SkillRegistry skills = new SkillRegistry();
        RagService rag = new RagService();
        load(skills);
        load(rag);
        return new ChecklistGenerator(skills, rag);
    }
}
