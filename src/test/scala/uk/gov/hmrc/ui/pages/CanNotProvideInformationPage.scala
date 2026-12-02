/*
 * Copyright 2023 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.ui.pages

import org.openqa.selenium.By
import uk.gov.hmrc.ui.conf.TestConfiguration
import uk.gov.hmrc.ui.driver.BrowserDriver

import scala.collection.JavaConverters.asScalaBufferConverter

object CanNotProvideInformationPage extends BrowserDriver with BasePage {

  val pageTitle: String =
    "Tell us why you can’t provide the files HMRC has asked for - Share Files Securely with HMRC - GOV.UK"

  override val pageUrl: String = s"${TestConfiguration.url("sdec-customer-frontend").trim}/cannot-provide-information"

  val messageTextBox:                  By = By.xpath("//textarea[@id='message']")
  val filesRequestedBanner:            By = By.cssSelector(".sdec-files-requested-banner h2")
  val validationErrorOnMessageTextBox: By = By.cssSelector("p.govuk-error-message")
  val validationErrorTitle:            By = By.cssSelector(".govuk-error-summary h2.govuk-error-summary__title")

  def bulletListOfFiles: Seq[String] =
    driver
      .findElements(By.cssSelector(".sdec-files-requested-banner__details ul li"))
      .asScala
      .map(_.getText.trim)
      .toSeq

  def validationErrorOnMessage(): String =
    getText(validationErrorOnMessageTextBox).split("\n").last.trim


}
