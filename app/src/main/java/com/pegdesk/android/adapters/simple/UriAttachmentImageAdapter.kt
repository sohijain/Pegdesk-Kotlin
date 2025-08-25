package com.pegdesk.android.adapters.simple


import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.size.Scale
import coil.transform.RoundedCornersTransformation
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ItemAttachmentCreateBinding
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.imageDetails.ImageDetailActivity
import java.io.File


class UriAttachmentImageAdapter(
    val showDelete: Boolean,
    val list: ArrayList<UriAttachmentPojo> = arrayListOf(),
) : RecyclerView.Adapter<UriAttachmentImageAdapter.ViewHolder>() {

    var itemRemoved: ((UriAttachmentPojo, Int) -> (Unit))? = null
    var inspectionStatus:String =""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAttachmentCreateBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bindItem(list[position])
    }

    override fun getItemCount(): Int {
        PegLog.d(TAG,"ImageList Size "+list.size)
        return list.size
    }

    fun inspectionActiveStatus(status:String){
        this.inspectionStatus =status
    }

    fun addToList(newList: List<UriAttachmentPojo>) {
        PegLog.d(TAG, "NewList $newList")
        val lastPos = list.size
        list.addAll(newList)
        val currentPos = list.size
        notifyItemRangeInserted(lastPos, currentPos)
    }

    fun editImageList(newList: List<UriAttachmentPojo>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemAttachmentCreateBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.removeIV.setOnClickListener {
                itemRemoved?.invoke(list.get(bindingAdapterPosition), bindingAdapterPosition)
                list.removeAt(bindingAdapterPosition)
                notifyItemRemoved(bindingAdapterPosition)
            }
            binding.removeIV.visibility = if (showDelete&&!inspectionStatus.contains("pending")) View.VISIBLE else View.GONE
            binding.imgVideoRemove.visibility =if (showDelete)View.VISIBLE else View.GONE
        }

        fun bindItem(uriAttachmentPojo: UriAttachmentPojo) {

            if (uriAttachmentPojo.uri != null) {
                if (!uriAttachmentPojo.uri.toString().contains("video")) {
                    binding.videoView.visibility = View.GONE
                    binding.videoViewThumbnail.visibility = View.GONE
                    binding.imgVideoRemove.visibility = View.GONE
                    binding.imageIv.load(uriAttachmentPojo.uri) {
                        transformations(RoundedCornersTransformation(25f))
                        scale(Scale.FIT)
                    }
                } else if (uriAttachmentPojo.uri.toString().contains("video")) {
                    binding.videoViewThumbnail.visibility = View.VISIBLE
                    binding.videoView.visibility = View.VISIBLE
                    binding.imgVideoRemove.visibility =if (showDelete)View.VISIBLE else View.GONE
                    binding.videoView.setVideoURI(uriAttachmentPojo.uri)
                    binding.videoView.seekTo(1000)

//  ........../////..........           DO NOT PLAY RESUME VIDEO HERE. IT WILL CRASH THE APP WHEN USER SELECTS MULTIPLE VIDEOS  ...//////////////......//////

                    /*  itemView.videoView.setOnPreparedListener {
                          itemView.videoProgress.visibility = View.GONE
                          itemView.videoView_thumbnail.visibility = View.VISIBLE
                          it.start()
                          it.pause()
                          it.setOnInfoListener(object : MediaPlayer.OnInfoListener {
                              override fun onInfo(
                                  mediaPlayer: MediaPlayer?,
                                  what: Int,
                                  extra: Int
                              ): Boolean {
                                  if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                                      itemView.videoView_thumbnail.visibility = View.GONE
                                  }
                                  return true
                              }
                          })
                      }*/
                }
            } else if (uriAttachmentPojo.attachmentsAttributesItem?.photoUrls?.small != null) {
                binding.videoView.visibility = View.GONE
                binding.videoViewThumbnail.visibility = View.GONE
                binding.imgVideoRemove.visibility = View.GONE
                binding.imageIv.load(uriAttachmentPojo.attachmentsAttributesItem.photoUrls.small) {
                    transformations(RoundedCornersTransformation(25f))
                    scale(Scale.FIT)
                }
            } /*else if (uriAttachmentPojo.attachmentsAttributesItem?.photoUrls?.videoUrl != null) {
                if (ConnectionCheckUtils.checkOnline(itemView.videoView.context)) {
                    itemView.videoView_thumbnail.visibility = View.VISIBLE
                    itemView.videoView.visibility = View.VISIBLE
                    itemView.imgVideoRemove.visibility =if (showDelete)View.VISIBLE else View.GONE
                    itemView.videoView.setVideoURI(uriAttachmentPojo.attachmentsAttributesItem?.photoUrls?.videoUrl.small.toUri())
                    itemView.videoView.seekTo(1000)
                                       *//*  itemView.videoView.setOnPreparedListener {
                          itemView.videoProgress.visibility = View.GONE
                          itemView.videoView_thumbnail.visibility = View.VISIBLE
                          it.start()
                          it.pause()
                          it.setOnInfoListener(object : MediaPlayer.OnInfoListener {
                              override fun onInfo(
                                  mediaPlayer: MediaPlayer?,
                                  what: Int,
                                  extra: Int
                              ): Boolean {
                                  if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                                      itemView.videoView_thumbnail.visibility = View.GONE
                                  }
                                  return true
                              }
                          })
                      }*//*

                    *//* itemView.videoView.setOnCompletionListener {
                         itemView.videoView_thumbnail.visibility = View.VISIBLE
                     }*//*

                    itemView.videoView.setOnErrorListener(MediaPlayer.OnErrorListener { mp, what, extra ->
                        true
                    })

                } else {
                    itemView.videoView.visibility = View.VISIBLE
                    itemView.imgVideoRemove.visibility =if (showDelete)View.VISIBLE else View.GONE
                    itemView.videoView_thumbnail.visibility = View.VISIBLE
                    val videoUri =
                        Uri.parse(uriAttachmentPojo.attachmentsAttributesItem?.photoUrls?.videoUrl.small)
                    itemView.videoView.setVideoURI(videoUri)
                    *//*    itemView.videoView.setOnPreparedListener {
                               itemView.videoProgress.visibility = View.GONE
                              itemView.videoView_thumbnail.visibility = View.VISIBLE
                            it.start()
                              it.pause()
                              it.setOnInfoListener(object : MediaPlayer.OnInfoListener {
                                  override fun onInfo(
                                      mediaPlayer: MediaPlayer?,
                                      what: Int,
                                      extra: Int
                                  ): Boolean {
                                      if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                                          itemView.videoView_thumbnail.visibility = View.GONE
                                      }
                                      return true
                                  }
                              })
                       }*//*

                    itemView.videoView.setOnErrorListener(MediaPlayer.OnErrorListener { mp, what, extra ->
                        true
                    })
                }
            }*/ else if (uriAttachmentPojo.attachmentsAttributesItem?.localImagePath != null) {
                if (uriAttachmentPojo.attachmentsAttributesItem?.localImagePath?.contains(".mp4") != true) {
                    binding.videoView.visibility = View.GONE
                    binding.videoViewThumbnail.visibility = View.GONE
                    binding.imgVideoRemove.visibility = View.GONE
                    val file = File(uriAttachmentPojo.attachmentsAttributesItem.localImagePath)
                    binding.imageIv.load(file) {
                        transformations(RoundedCornersTransformation(25f))
                        scale(Scale.FIT)
                    }
                } else if (uriAttachmentPojo.attachmentsAttributesItem.localImagePath.contains(".mp4")) {
                    binding.videoView.visibility = View.VISIBLE
                    binding.imgVideoRemove.visibility =if (showDelete)View.VISIBLE else View.GONE
                    binding.videoViewThumbnail.visibility = View.VISIBLE
                    binding.videoView.setVideoURI(uriAttachmentPojo.attachmentsAttributesItem.localImagePath.toUri())
                    /*itemView.videoView.setOnPreparedListener {
                           itemView.videoProgress.visibility = View.GONE
                           itemView.videoView_thumbnail.visibility = View.VISIBLE
                         it.start()
                           it.pause()
                           it.setOnInfoListener(object : MediaPlayer.OnInfoListener {
                               override fun onInfo(
                                   mediaPlayer: MediaPlayer?,
                                   what: Int,
                                   extra: Int
                               ): Boolean {
                                   if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                                       itemView.videoView_thumbnail.visibility = View.GONE
                                   }
                                   return true
                               }
                           })
                    }*/

                }
            } else if (uriAttachmentPojo.attachmentsAttributesItem?.localImageUri != null) {
                if (uriAttachmentPojo.attachmentsAttributesItem?.localImageUri?.contains("video") != true) {
                    binding.videoView.visibility = View.GONE
                    binding.videoViewThumbnail.visibility = View.GONE
                    binding.imgVideoRemove.visibility =if (showDelete)View.VISIBLE else View.GONE
                    val uri = Uri.parse(uriAttachmentPojo.attachmentsAttributesItem.localImageUri)
                    binding.imageIv.load(uri) {
                        transformations(RoundedCornersTransformation(25f))
                        scale(Scale.FIT)
                    }
                } else if (uriAttachmentPojo.attachmentsAttributesItem.localImageUri?.contains("video")!!) {
                    binding.videoView.visibility = View.VISIBLE
                    binding.imgVideoRemove.visibility =if (showDelete)View.VISIBLE else View.GONE
                    binding.videoViewThumbnail.visibility = View.VISIBLE
                    binding.videoView.setVideoURI(uriAttachmentPojo.attachmentsAttributesItem.localImageUri.toUri())
                    binding.videoView.setOnPreparedListener {
                        /*it.start()
                        it.pause()
                        it.setOnInfoListener(object : MediaPlayer.OnInfoListener {
                            override fun onInfo(
                                mediaPlayer: MediaPlayer?,
                                what: Int,
                                extra: Int
                            ): Boolean {
                                if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                                    itemView.videoView_thumbnail.visibility = View.GONE
                                }
                                return true
                            }
                        })*/
                    }
                }
            }

            binding.imageIv.setOnClickListener {

                val intent = Intent(itemView.context, ImageDetailActivity::class.java)
                intent.putParcelableArrayListExtra(PegDeskExtraIntent.PHOTO_URL, list)
                intent.putExtra(PegDeskExtraIntent.CURRENT_POSITION,bindingAdapterPosition)
                itemView.context.startActivity(intent)

            }

        }

    }
}

