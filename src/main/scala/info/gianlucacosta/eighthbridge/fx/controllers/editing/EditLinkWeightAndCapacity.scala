package info.gianlucacosta.eighthbridge.fx.controllers.editing

import info.gianlucacosta.eighthbridge.core.facets.{HasBoundedWeightSettable, Weight}
import info.gianlucacosta.eighthbridge.fx.VisualLink
import info.gianlucacosta.eighthbridge.fx.controllers.primitive.EditLink
import info.gianlucacosta.helios.fx.dialogs.InputDialogs

trait EditLinkWeightAndCapacity extends EditLink {
  override type L <:
    VisualLink with HasBoundedWeightSettable

  def minValueForCapacity: Weight =
    0

  def maxValueForCapacity: Weight =
    Weight.MaxValue

  protected val enforceFiniteCapacity: Boolean

  private def askForInfiniteCapacity(): Option[Boolean] =
    InputDialogs.askYesNoCancel(
      message =
        "Set infinite capacity?",
      header =
        "Edit link..."
    )

  private def askForFiniteCapacity(link: L): Option[Weight] =
    InputDialogs.askForDouble(
      message =
        "Capacity:",
      initialValue =
        if (link.capacity.isInfinite)
          link.weight
        else
          link.capacity,
      minValue =
        Math.max(minValueForCapacity, link.demand),
      maxValue =
        maxValueForCapacity,
      header =
        "Edit link..."
    )

  private def askForCappedWeight(link: L, updatedCapacity: Weight): Option[Weight] =
    InputDialogs.askForDouble(
      message =
        "Weight:",
      initialValue =
        link.weight,
      minValue =
        link.demand,
      maxValue =
        updatedCapacity,
      header =
        "Edit link..."
    )

  override protected def doEditLink(link: L): Option[L] = {
    val updatedCapacity: Option[Weight] =
      if (enforceFiniteCapacity)
        askForFiniteCapacity(link)
      else
        askForInfiniteCapacity()
          .flatMap(infiniteCapacity =>
            if (infiniteCapacity)
              Some(Weight.PositiveInfinity)
            else
              askForFiniteCapacity(link)
          )

    updatedCapacity
      .flatMap(updatedCapacity => {
          askForCappedWeight(link, updatedCapacity)
          .map(newWeight =>
            link.setWeight(
              weight =
                newWeight,
              capacity =
                updatedCapacity
            )
          )
      })
  }
}
