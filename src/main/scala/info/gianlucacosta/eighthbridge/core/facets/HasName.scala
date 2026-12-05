package info.gianlucacosta.eighthbridge.core.facets

import info.gianlucacosta.helios.facets.Facet

import scala.language.implicitConversions

/**
 * Object having a name
 */
trait HasName extends Facet {
  def name: String

  override def toString: String =
    name
}

object HasName {
  implicit class NamedPairExtensions[T <: HasName, U <: HasName](self: (T, U)) {
    val namePair: (String, String) =
      (self._1.name, self._2.name)

    val sortedNamePair: (String, String) =
      if (self._1.name <= self._2.name)
        (self._1.name, self._2.name)
      else
        (self._2.name, self._1.name)
  }

  implicit class NamedIterableExtensions(self: Iterable[HasName]) {
    def sortedNames: List[String] =
      self
        .map(_.name)
        .toList
        .sorted
  }
}