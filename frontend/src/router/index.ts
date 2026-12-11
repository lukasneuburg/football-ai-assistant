import { createRouter, createWebHistory } from 'vue-router'
import ExercisesView from '../views/ExercisesView.vue'
import NewExerciseView from '../views/NewExerciseView.vue'

const router = createRouter({
    history: createWebHistory(),

    routes: [
        {
            path: '/',
            redirect: '/exercises',
        },
        {
            path: '/exercises',
            name: 'exercises',
            component: ExercisesView,
        },
        {
            path: '/trainings',
            name: 'trainings',
            component: () => import('../views/TrainingsView.vue'),
        },
        {
            path: '/exercises/new',
            name: 'new-exercise',
            component: NewExerciseView,
        },
        {
            path: '/exercises/:id/edit',
            name: 'edit-exercise',
            component: () => import('../views/EditExerciseView.vue'),
        },
        {
            path: '/trainings/new',
            name: 'new-training',
            component: () => import('../views/NewTrainingView.vue'),
        },
        {
            path: '/trainings/:id',
            name: 'training-detail',
            component: () => import('../views/TrainingDetailView.vue'),
        },
        {
            path: '/trainings/:id/edit',
            name: 'edit-training',
            component: () => import('../views/EditTrainingView.vue'),
        },
    ],
})

export default router