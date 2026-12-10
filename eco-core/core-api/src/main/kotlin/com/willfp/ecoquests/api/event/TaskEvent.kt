package com.willfp.ecoquests.api.event

import com.willfp.ecoquests.api.task.Task

/** An event about one task. */
interface TaskEvent {
    /** The task. */
    val task: Task
}
