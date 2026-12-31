package wiki.ecohub.ecoquests.api.event

import wiki.ecohub.ecoquests.api.task.Task

/** An event about one task. */
interface TaskEvent {
    /** The task. */
    val task: Task
}
