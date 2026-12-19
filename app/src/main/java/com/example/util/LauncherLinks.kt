package com.example.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri

object LauncherLinks {
  const val OFFICIAL_WEBSITE_URL =
    "https://san22112927-lawncher.editor.wix.com/edit/od-mobile/871088ff-54c9-414a-bde5-6d6cfa9d90fa" +
      "?metaSiteId=28a6735c-e7d9-414a-bde5-6d6cfa9d90fa&scFlow=regular&actionContext=Prompt+Page" +
      "&referralInfo=dashboard-setup&http_referrer=https%3A%2F%2Fmanage.wix.com%2Fdashboard" +
      "%2F28a6735c-e7d9-414a-bde5-6d6cfa9d90fa%2Fsetup%3Fref%3Dchat_domain&aiSiteCreation=true" +
      "&siteData=eyJidXNpbmVzc190ZXJtIjoiUHJvZHVjdCBMYW5kaW5nIFBhZ2UiLCJzaXRlX25hbWUiOiJMQVdOQ0hFUiIsInNpdGVfZGVzY3JpcHRpb24iOiIiLCJwaG90b190aGVtZSI6IiIsInRvbmVfb2Zfdm9pY2UiOiIiLCJpbnN0YWxsZWRfYXBwcyI6WyIyMjVkZDkxMi03ZGVhLTQ3MzgtODY4OC00YjhjNjk1NWZmYzIiLCIxOTYxNzVjYS0wYzFlLTQxZWMtOWY5YS1jZWFmZGE0NWIyYmQiLCIzMzNiNDU2ZS1kZDQ4LTRkNmItYjMyYi05ZmQ0OGQ3NGUxNjMiLCJkZWIxOGVmMS1lMGM2LTQ2NjgtYTdiYy00YTEzNzg1ZWI1YjciLCIyMTUyMzhlYi1yMmE1LTRjMzYtOWU3Yi1lN2MwODAyNWUwNGUiLCIxNGJjZGVkNy0wMDY2LTdjMzUtMTRkNy00NjZjYjNmMDkxMDMiLCIxMzgwYjcwMy1jZTgxLWZmMDUtZjExNS0zOTU3MWQ5NGRmY2QiXX0&lang=en"

  const val GITHUB_REPO_URL = "https://github.com/san22112927-crypto/Lawn"
  const val GITHUB_RELEASES_API_URL = "https://api.github.com/repos/san22112927-crypto/Lawn/releases/latest"

  fun openExternalUrl(context: Context, url: String): Boolean {
    return runCatching {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }
}
