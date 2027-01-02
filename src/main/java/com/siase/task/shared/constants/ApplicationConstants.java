package com.siase.task.shared.constants;

import java.util.Set;

public class ApplicationConstants {
    public static final Set<String> ALLOWED_TASK_SORT_FIELDS = Set.of(
            "id","title","description","status"
    );
    public static final Set<String> ALLOWED_PROJECT_SORT_FIELDS = Set.of("id", "name");

}
