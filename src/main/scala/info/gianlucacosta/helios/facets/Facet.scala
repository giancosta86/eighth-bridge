package info.gianlucacosta.helios.facets

import scala.reflect.{ClassTag, classTag}

trait Facet

//TODO! To Helios-core?
object Facet {
  private val Prefix: String =
    "Has"

  private val OptionalModifier: String =
    "Optional"

  implicit class FacetClassExtensions(self: Class[_]) {
    def isFacet: Boolean =
      classOf[Facet].isAssignableFrom(self) &&
        self.getSimpleName.startsWith(Prefix)
  }

  implicit class FacetExtensions(self: Class[_ <: Facet]) {
    require(self.isFacet)

    def facetCore: String =
      self
        .getSimpleName
        .stripPrefix(Prefix)
        .stripPrefix(OptionalModifier)

    def getterName: String = {
      val core =
        self.facetCore

      core.charAt(0).toLower + core.substring(1)
    }

    def tryGet(source: AnyRef)(consumer: (Any) => Unit): Unit = {
      if (self.isAssignableFrom(source.getClass)) {
        println("$$$$$$$$$$RRRRR$$$$$$$$$$ ---> " + getterName)

        val getter =
          source
            .getClass
            .getMethod(getterName)

        val value =
          getter.invoke(source)

        consumer(value)
      }
    }
  }

  def as[TFacet <: Facet: ClassTag](instance: AnyRef): Option[TFacet] =
    instance match {
      case instance if classTag[TFacet].runtimeClass.isInstance(instance) =>
        Some(instance.asInstanceOf[TFacet])

      case _ =>
        None
    }
}
