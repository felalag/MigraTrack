package com.migratrack.app.feature.episode

import com.migratrack.app.generated.resources.Res
import com.migratrack.app.generated.resources.medication_class_message
import com.migratrack.app.generated.resources.medication_class_other
import com.migratrack.app.generated.resources.medication_class_simple_analgesic
import com.migratrack.app.generated.resources.medication_class_triptan
import com.migratrack.app.platform.SheetAction
import com.migratrack.app.platform.SystemDialogs
import com.migratrack.app.ui.getString
import com.migratrack.domain.model.DrugClass

/** Asks for the class of the custom medication [name]. Null when the user closes the sheet: the medication then has no class. */
suspend fun SystemDialogs.chooseDrugClass(name: String): DrugClass? {
    val classes = listOf(
        DrugClass.Triptan to Res.string.medication_class_triptan,
        DrugClass.SimpleAnalgesic to Res.string.medication_class_simple_analgesic,
        DrugClass.Other to Res.string.medication_class_other,
    )
    val choice = chooseAction(
        title = name,
        message = getString(Res.string.medication_class_message),
        actions = classes.map { (_, label) -> SheetAction(getString(label)) },
    )
    return choice?.let { classes[it].first }
}
