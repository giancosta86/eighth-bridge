package info.gianlucacosta.helios.facets

import info.gianlucacosta.helios.facets.Facet.FacetClassExtensions
import info.gianlucacosta.helios.reflection.ClassExtensions

trait SettableFacet extends Prototype with Facet

object SettableFacet {
  private val Suffix: String =
    "Settable"

  implicit class SettableFacetClassExtensions(self: Class[_]) {
    def isSettableFacet: Boolean =
      self.isFacet &&
        self.getSimpleName.endsWith(Suffix)
  }

  implicit class SettableFacetExtensions(self: Class[_ <: SettableFacet]) {
    require(self.isSettableFacet)

    def dualReadable: Class[_ <: Facet] = {
      val readableFacetSimpleName =
        self
          .getSimpleName
          .stripSuffix(Suffix)

      val readableFacetName =
        self.getPackage.getName + "." + readableFacetSimpleName

      self
        .getClassLoader
        .loadClass(readableFacetName)
        .asInstanceOf[Class[_ <: Facet]]
    }

    def settableFacetCore: String =
      self
        .facetCore
        .stripSuffix(Suffix)

    def setterName: String =
      "set" + settableFacetCore

    def set[T <: AnyRef](target: T, value: Any): T = {
      println("$$$$$$$$$$WWWWW$$$$$$$$$$ ---> " + setterName)

      val setter =
        self
          .getMethods
          .filter(_.getName == setterName)
          .filter(_.getParameterCount == 1)
          .head

      setter
        .invoke(
          target,
          value.asInstanceOf[AnyRef]
        )
        .asInstanceOf[T]
    }
  }

  implicit class AnyRefExtensions[T <: AnyRef](self: T) {
    def settableFacets: Set[Class[_ <: SettableFacet]] =
      self
        .getClass
        .allTraits
        .filter(_.isSettableFacet)
        .map(_.asSubclass(classOf[SettableFacet]))

    def copyFacetsFrom(
                        source: AnyRef,
                        includedFacets: Set[Class[_ <: SettableFacet]] =
                        Set(),
                        excludedFacets: Set[Class[_ <: SettableFacet]] =
                        Set()
                      ): T = {
      val originalSettableFacets =
        self.settableFacets

      val actualIncludedFacets =
        if (includedFacets.nonEmpty)
          originalSettableFacets & includedFacets
        else
          originalSettableFacets

      val actualSettableFacets =
        actualIncludedFacets -- excludedFacets

      actualSettableFacets.foldLeft(self)((cumulatedResult, settableFacet) => {
        var actualResult =
          cumulatedResult

        settableFacet
          .dualReadable
          .tryGet(source) {sourceValue =>
            println(s"${sourceValue.getClass} ::::::::: ${sourceValue}")

            actualResult =
              settableFacet.set(
                actualResult,
                sourceValue
              )
          }

        actualResult
      })
    }
  }
}