package com.gymwatch.app

import androidx.annotation.DrawableRes

data class Exercise(val name: String, @param:DrawableRes val icon: Int)

/** Days -> blocks -> exercises. Blocks follow the borders in the source sheet. */
val routine: List<List<List<Exercise>>> = listOf(
    listOf(
        listOf(
            Exercise("Pecho en maquina inclinada", R.drawable.ex_machine_chest_press),
            Exercise("Dominadas", R.drawable.ex_pull_up),
            Exercise("Peso muerto", R.drawable.ex_deadlift),
            Exercise("Gemelo en maquina", R.drawable.ex_standing_calf_raise),
        ),
        listOf(
            Exercise("Cuadriceps", R.drawable.ex_leg_extension),
            Exercise("Gluteos", R.drawable.ex_glute_bridge),
            Exercise("Sit up", R.drawable.ex_crunch),
            Exercise("Elevaciones frontales disco", R.drawable.ex_plate_front_raise),
        ),
        listOf(
            Exercise("Biceps alternados manc", R.drawable.ex_bicep_curl),
            Exercise("Triceps Frances banco plano", R.drawable.ex_skull_crusher),
            Exercise("Plancha frontal", R.drawable.ex_plank),
            Exercise("Espinales", R.drawable.ex_back_extension),
        ),
    ),
    listOf(
        listOf(
            Exercise("Press pecho en banco barra", R.drawable.ex_bench_press),
            Exercise("Sentadilla", R.drawable.ex_squat),
            Exercise("Dorsales adelante", R.drawable.ex_lat_pulldown),
            Exercise("Biceps martillo", R.drawable.ex_hammer_curl),
        ),
        listOf(
            Exercise("Triceps Dipping entre dos bancos", R.drawable.ex_bench_dip),
            Exercise("Espinales superman", R.drawable.ex_superman),
            Exercise("Abdominales visagra", R.drawable.ex_v_up),
            Exercise("Plancha lateral", R.drawable.ex_side_plank),
        ),
        listOf(
            Exercise("Isquitibiales sentado", R.drawable.ex_seated_leg_curl),
            Exercise("Aductores y Aductores polea", R.drawable.ex_cable_standing_hip_adduction),
            Exercise("Press hombro maquina", R.drawable.ex_machine_shoulder_press),
        ),
    ),
    listOf(
        listOf(
            Exercise("Press banco inclinado", R.drawable.ex_incline_bench_press),
            Exercise("Remo polea baja", R.drawable.ex_seated_row),
            Exercise("Estocada", R.drawable.ex_forward_lunge),
            Exercise("Gemelos maquina", R.drawable.ex_seated_calf_raise),
        ),
        listOf(
            Exercise("Izquio Camilla", R.drawable.ex_lying_leg_curl),
            Exercise("Vuelos posteriores (peck deck)", R.drawable.ex_reverse_pec_deck),
            Exercise("Plancha frontal alta", R.drawable.ex_push_up),
            Exercise("Espinales cruzados", R.drawable.ex_bird_dog),
        ),
        listOf(
            Exercise("Sentadilla Sumo", R.drawable.ex_dumbbell_sumo_squat),
            Exercise("Biceps polea baja barrita", R.drawable.ex_cable_curl),
            Exercise("Tricep polea alta soga", R.drawable.ex_rope_tricep_pushdown),
            Exercise("Elevaciones de piernas zoma media", R.drawable.ex_lying_leg_raise),
        ),
    ),
)
