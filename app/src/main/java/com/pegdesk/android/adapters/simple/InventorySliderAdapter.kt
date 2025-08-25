package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.MediaController
import androidx.core.net.toUri
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
import coil.load
import coil.transform.RoundedCornersTransformation
import com.github.chrisbanes.photoview.PhotoView
import com.pegdesk.android.adapters.simple.TAG
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.databinding.SliderItemContainerBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.TicketPreviewAttachmentPojo
import com.pegdesk.android.utils.PegLog
import java.io.File

class InventorySliderAdapter(val context: Context, val list: List<TicketPreviewAttachmentPojo>) : PagerAdapter() {


    private var inflater: LayoutInflater? = null
    var imgDisplay: PhotoView? = null


    override fun getCount(): Int {
        return list.size
    }

    override fun isViewFromObject(view: View, `object`: Any): Boolean {

        return view === `object`
    }

    @SuppressLint("ResourceType")
    override fun instantiateItem(container: ViewGroup, position: Int): Any {
        inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val binding = SliderItemContainerBinding.inflate(inflater!!, container, false)
        val view = binding.root


        val uriAttachmentPojo = list[position]
        PegLog.d("InventoryImageSlider ",list.toString())

        if (uriAttachmentPojo.attachmentPath != null) {
            if(!uriAttachmentPojo.attachmentPath.photoUrls.toString().contains("video")) {
                binding.fullVideoView.visibility = View.GONE
                binding.imgSlider.load(uriAttachmentPojo.attachmentPath.photoUrls?.original) {
                    // transformations(RoundedCornersTransformation(PegDeskConstants.ATTACHMENT_ROUNDED_CORNER_SIZE))

                }
                binding.imgSlider
            }
            else if (uriAttachmentPojo.uri.toString().contains("video")){
                binding.videoProgress.visibility = View.VISIBLE
                binding.fullVideoView.visibility = View.VISIBLE
                binding.fullVideoView.setVideoURI(uriAttachmentPojo.uri)
                val mediaController = MediaController(binding.fullVideoView.context)
                binding.fullVideoView.setMediaController(mediaController)
                mediaController.setAnchorView(binding.fullVideoView)
                binding.fullVideoView.setOnPreparedListener{
                    binding.videoProgress.visibility = View.GONE
                    it.start()
                    it.pause()
                }
            }
        }
        else if (uriAttachmentPojo.attachmentsAttributesItem?.photoUrls?.medium != null) {
            PegLog.d(TAG,"ImageUrl "+uriAttachmentPojo.attachmentsAttributesItem.photoUrls.medium)
            binding.fullVideoView.visibility = View.GONE
            binding.imgSlider.load(uriAttachmentPojo.attachmentsAttributesItem.photoUrls.medium) {

            }

        }
        /*else if (uriAttachmentPojo.attachmentsAttributesItem?.photoUrls?.videoUrl!=null){
            view.videoProgress.visibility =View.VISIBLE
            view.fullVideoView.visibility =View.VISIBLE
            view.fullVideoView.setVideoURI(uriAttachmentPojo.attachmentsAttributesItem?.photoUrls?.videoUrl.small.toUri())
            val mediaController =MediaController(view.fullVideoView.context)
            view.fullVideoView.setMediaController(mediaController)
            mediaController.setAnchorView(view.fullVideoView)
            view.fullVideoView.setOnPreparedListener{
                view.videoProgress.visibility =View.GONE
                it.start()
                it.pause()
            }

            view.fullVideoView.setOnErrorListener(MediaPlayer.OnErrorListener { mp, what, extra ->
                PegLog.d(TAG, "Error-->$what")
                true
            })

        }*/ else if (uriAttachmentPojo.attachmentsAttributesItem?.localImagePath != null) {
            if (uriAttachmentPojo.attachmentsAttributesItem?.localImagePath?.contains(".mp4") == false) {
                binding.fullVideoView.visibility = View.GONE
                val localImagePath = uriAttachmentPojo.attachmentsAttributesItem?.localImagePath
                if (localImagePath != null) {
                    val file = File(localImagePath)
                    binding.imgSlider.load(file) {
                        transformations(RoundedCornersTransformation(PegDeskConstants.ATTACHMENT_ROUNDED_CORNER_SIZE))
                    }
                }
            }

            else if (uriAttachmentPojo.attachmentsAttributesItem.localImagePath.contains(".mp4")) {
                binding.videoProgress.visibility = View.VISIBLE
                binding.fullVideoView.visibility = View.VISIBLE
                binding.fullVideoView.setVideoURI(uriAttachmentPojo.attachmentsAttributesItem.localImagePath.toUri())
                val mediaController = MediaController(binding.fullVideoView.context)
                binding.fullVideoView.setMediaController(mediaController)
                mediaController.setAnchorView(binding.fullVideoView)
                binding.fullVideoView.setOnPreparedListener{
                    binding.videoProgress.visibility = View.GONE
                    it.start()
                    it.pause()
                }

            }
        }else if (uriAttachmentPojo.attachmentsAttributesItem?.localImageUri != null) {
            if (!(uriAttachmentPojo.attachmentsAttributesItem?.localImageUri?.contains("video") == true)) {
                binding.fullVideoView.visibility = View.GONE
                val uri = Uri.parse(uriAttachmentPojo.attachmentsAttributesItem.localImageUri)
                binding.imgSlider.load(uri) {
                    transformations(RoundedCornersTransformation(PegDeskConstants.ATTACHMENT_ROUNDED_CORNER_SIZE))
                }
            }
            else if (uriAttachmentPojo.attachmentsAttributesItem.localImageUri?.contains("video")!!) {
                binding.videoProgress.visibility = View.VISIBLE
                binding.fullVideoView.visibility = View.VISIBLE
                binding.fullVideoView.setVideoURI(uriAttachmentPojo.attachmentsAttributesItem.localImageUri.toUri())
                val mediaController = MediaController(binding.fullVideoView.context)
                binding.fullVideoView.setMediaController(mediaController)
                mediaController.setAnchorView(binding.fullVideoView)
                binding.fullVideoView.setOnPreparedListener {
                    binding.videoProgress.visibility = View.GONE
                    it.start()
                    it.pause()
                }
            }
        }

        val vp = container as ViewPager
        if(view.getParent() != null) {
            ((view.getParent())as ViewGroup).removeView(view); // <- fix
        }
        vp.addView(view, 0)
        return view
    }

    override fun destroyItem(container: ViewGroup, position: Int, `object`: Any) {
        val vp = container as ViewPager
        val view = `object` as View
        vp.removeView(view)
    }

}
